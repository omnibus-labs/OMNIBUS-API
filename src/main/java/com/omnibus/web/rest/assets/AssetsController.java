package com.omnibus.web.rest.assets;

import java.util.List;
import java.util.stream.Collectors;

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

import com.omnibus.application.assets.AssetsService;
import com.omnibus.domain.assets.Assets;
import com.omnibus.infra.annotation.VDUD;
import com.omnibus.web.rest.assets.dto.AssetsRequest;
import com.omnibus.web.rest.assets.dto.AssetsResponse;
import com.omnibus.web.rest.assets.swagger.AssetsControllerSwagger;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/assets")
public class AssetsController implements AssetsControllerSwagger{

    private final AssetsService assetService;

    @Override
    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<List<AssetsResponse>> findImages(){
        return ResponseEntity.ok().body(
              assetService.findAssets()
                            .stream()
                            .map(AssetsResponse::of)
                            .collect(Collectors.toList())
        );
    }

    @Override
    @RequestMapping(value = "/{path}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_GIF_VALUE})
    public ResponseEntity<byte[]> requestLoadImage(@PathVariable(value = "path") @VDUD final String path){
        return ResponseEntity.ok(assetService.loadAssets(path));
    }

    @Override
    @RequestMapping(value = "/streaming/{path}", method = RequestMethod.GET)
    public ResponseEntity<StreamingResponseBody> requestStreamingFile(@PathVariable(value = "path") @VDUD final String path){
        Assets assets = assetService.findAssetsByEncryptFileName(path);
        return ResponseEntity.ok().header(HttpHeaders.ACCEPT_RANGES, "bytes").contentType(MediaType.parseMediaType(assets.getContentType())).body(assetService.streamingAssets(assets, path));
    }

    @Override
    @RequestMapping(value = "/upload", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AssetsResponse> requestUploadFile(final HttpServletRequest request , @RequestPart("file") MultipartFile file){
        return ResponseEntity.ok().body(
            AssetsResponse.of(assetService.createAssets(AssetsRequest.of(file,request)))
        );
    }

}
