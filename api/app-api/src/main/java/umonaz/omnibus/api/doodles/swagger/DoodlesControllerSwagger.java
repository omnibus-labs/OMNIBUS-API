package umonaz.omnibus.api.doodles.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;
import umonaz.omnibus.api.doodles.response.DoodleImageResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "doodle", description = "낙서 API")
public interface DoodlesControllerSwagger {

    @Operation(
            summary = "피드에서 다른 사용자의 문에 낙서 저장",
            description =
                    """
            피드에서 남의 문에 그린 낙서를 저장한다. 로그인한 사용자면 문 주인이 아니어도 올릴 수 있다.

            올리는 것은 이번에 그린 선이 아니라 **합성이 끝난 PNG 한 장**이다.
            클라이언트가 기존 doodleImageUrl 을 배경으로 깔고 그 위에 선과 지우개를 얹어 export 한 결과를 보낸다.
            서버는 스트로크를 저장하거나 병합하지 않으며, 문 하나의 낙서는 언제나 PNG 한 장이다.

            저장에 성공하면 문에 붙어 있던 이전 낙서 자산은 회수되고 응답의 doodleImageUrl 로 교체된다.
            이 값은 GET /api/door/by-user/{userId} 의 doodleImageUrl 과 같은 값이라 문을 다시 조회하지 않아도 된다.

            같은 문에 동시에 두 건이 올라오면 나중에 커밋된 요청이 남는다(last write wins).
            앞선 요청이 그린 선은 그 요청의 배경에 없었으므로 사라진다.

            이미지 규격
            - PNG(RGBA). 지운 자리는 투명이어야 문 배경이 비친다.
            - 512KB 이하. 권장 export 크기는 500 x 500 이다.
            - 판정은 Content-Type 이 아니라 파일 앞머리의 PNG 시그니처로 한다.

            - `DOODLE-003` PNG 가 아니거나 크기를 넘음
            - `DOOR-001` 해당 문이 없음
            """)
    ApiEntity<DoodleImageResponse> requestSaveDoodleImage(
            @ValidUUID String doorId,
            @Parameter(description = "합성이 끝난 낙서 PNG") MultipartFile doodleImage,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
