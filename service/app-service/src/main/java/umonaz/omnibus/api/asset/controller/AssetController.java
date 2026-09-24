package umonaz.omnibus.api.asset.controller;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import umonaz.omnibus.api.asset.response.AssetsResponse;
import umonaz.omnibus.api.asset.swagger.AssetControllerSwagger;
import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.asset.service.AssetService;
import umonaz.omnibus.file.MultipartImageFile;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;

@RestController
@RequestMapping(value = "/api/asset")
public class AssetController implements AssetControllerSwagger {

    private final AssetService assetService;

    private final String IMAGE_PREFIX;

    public AssetController(AssetService assetService, @Value("${asset.full-url}") String prefixPath) {
        this.assetService = assetService;
        this.IMAGE_PREFIX = prefixPath;
    }

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ApiEntity<List<AssetsResponse>> findImages(@LoginToken UUID loginUserId) {
        return ApiEntity.ok(assetService.findAssets(loginUserId).stream()
                .map(AssetsResponse::of)
                .toList());
    }

    @Override
    @RequestMapping(
            value = "/{path}",
            method = RequestMethod.GET,
            produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_GIF_VALUE})
    public ResponseEntity<StreamingResponseBody> requestLoadImage(@PathVariable(value = "path") final String path) {

        Asset image = assetService.findAsset(path);

        // 업로드 관문이 이미지만 통과시키지만, 그 관문이 생기기 전에 저장된 행이 남아 있다. 저장된 값을 그대로
        // 헤더에 싣는 자리라 여기서 한 번 더 막는다. 관문 하나가 뚫려도 서비스 도메인에서 문서가 렌더링되지는 않는다.
        if (!image.isImage()) {
            throw new AssetNotImageException();
        }

        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(15, TimeUnit.DAYS).cachePublic())
                .contentType(MediaType.parseMediaType(image.getContentType()))
                // 이미지를 그리는 데 필요 없는 능력을 모두 끈다. 이 응답이 문서로 해석되더라도 스크립트가 돌지 않는다.
                .header("Content-Security-Policy", "default-src 'none'; sandbox")
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(assetService.findImage(image));
    }

    @Override
    @RequestMapping(value = "/upload", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiEntity<AssetsResponse> requestUploadFile(
            @LoginToken UUID loginUserId, @RequestPart("file") MultipartFile file) {
        return ApiEntity.ok(AssetsResponse.of(assetService.createAsset(AssetCommand.builder()
                .file(MultipartImageFile.of(file))
                .prefixPath(IMAGE_PREFIX)
                .uploaderId(loginUserId)
                .build())));
    }
}
