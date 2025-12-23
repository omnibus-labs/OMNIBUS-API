package umonaz.omnibus.api.assets.swagger;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import umonaz.omnibus.api.assets.response.AssetsResponse;

@Tag(name = "assets", description = "파일 처리 API")
public interface AssetsControllerSwagger {

    @Operation(description = "모든 파일 불러옵니다", summary = "파일 전체 조회")
    public ResponseEntity<List<AssetsResponse>> findImages();

    @Operation(description = "파일을 암호화하여 업로드합니다", summary = "파일 암호화 업로드")
    public ResponseEntity<AssetsResponse> requestUploadFile(MultipartFile file);

    @Operation(description = "이미지를 불러옵니다", summary = "이미지 조회")
    public ResponseEntity<byte[]> requestLoadImage(final String path);
}
