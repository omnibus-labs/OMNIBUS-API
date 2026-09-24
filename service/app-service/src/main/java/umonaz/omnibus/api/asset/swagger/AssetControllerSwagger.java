package umonaz.omnibus.api.asset.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import umonaz.omnibus.api.asset.response.AssetsResponse;
import umonaz.omnibus.response.ApiEntity;

@Tag(name = "assets", description = "파일 처리 API")
public interface AssetControllerSwagger {

    @Operation(
            description = "로그인 사용자가 업로드한 리소스 중 회수되지 않은 것을 불러옵니다. 다른 사용자의 리소스와 공용 리소스는 담지 않습니다.",
            summary = "내 리소스 조회")
    ApiEntity<List<AssetsResponse>> findImages(@Parameter(hidden = true) UUID loginUserId);

    @Operation(
            description = "리소스(이미지)를 암호화하여 업로드합니다. 업로드한 사용자가 에셋에 기록되며, "
                    + "프로필 이미지(PATCH /api/users/me)로 연결할 수 있는 것은 본인이 업로드한 에셋뿐입니다. "
                    + "업로드 전에 저장 용량 한도를 검사하고, 남은 용량이 부족하면 413(USER-STORAGE-001)으로 거절합니다.",
            summary = "파일 암호화 업로드")
    ApiEntity<AssetsResponse> requestUploadFile(@Parameter(hidden = true) UUID loginUserId, MultipartFile file);

    @Operation(description = "이미지를 불러옵니다", summary = "이미지 조회")
    ResponseEntity<StreamingResponseBody> requestLoadImage(final String path);
}
