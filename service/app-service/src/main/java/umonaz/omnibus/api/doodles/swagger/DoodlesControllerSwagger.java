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

            **오픈 베타 동안 피드 낙서는 보상형 광고 시청 1회를 쓴다.** 광고를 띄울 때 SSV 옵션에
            `userId`(로그인 UUID)와 `customData={"purchaseType":"DOODLE","targetUserId":"<문 주인 UUID>"}` 를 넣어야 한다.
            서버가 그 둘로 아직 쓰지 않은 리워드를 찾아 1건 소비하며, 리워드가 없으면 자산을 만들기 전에 거절한다.
            내 문에 그리는 MY DOOR 낙서(`POST /api/mydoor/doodles`)는 무료다 — 유료·무료를 가르는 것은 요청이 아니라
            문 주인이 올린 사람과 같은지다.

            올리는 것은 이번에 그린 선이 아니라 **합성이 끝난 PNG 한 장**이다.
            클라이언트가 기존 doodleImageUrl 을 배경으로 깔고 그 위에 선과 지우개를 얹어 export 한 결과를 보낸다.
            서버는 스트로크를 저장하거나 병합하지 않으며, 문 하나의 낙서는 언제나 PNG 한 장이다.

            저장에 성공하면 문에 붙어 있던 이전 낙서 자산은 회수되고 응답의 doodleImageUrl 로 교체된다.
            이 값은 GET /api/door/by-user/{userId} 의 doodleImageUrl 과 같은 값이라 문을 다시 조회하지 않아도 된다.

            같은 문에 동시에 두 건이 올라오면 나중에 커밋된 요청이 남는다(last write wins).
            앞선 요청이 그린 선은 그 요청의 배경에 없었으므로 사라진다.

            이미지 규격
            - PNG(RGBA). 지운 자리는 투명이어야 문 배경이 비친다.
            - **가로 : 세로 = 3 : 5.** 권장 export 크기는 500 x 833 이다(300 x 500 도 같은 비율이라 무방하다).
            - 512KB 이하.
            - 판정은 Content-Type 이 아니라 파일 앞머리의 PNG 시그니처로 한다.

            비율이 3 : 5 여야 하는 이유는 문 표면이 3 : 5 이기 때문이다.
            낙서 좌표는 export 하는 캔버스 크기로 굳으므로, 정사각형으로 export 하면 문에 얹을 때
            어느 화면에선가 한 축이 늘어난다. 문과 같은 비율로 내보내면 피드와 MY DOOR 가 같은 그림을 그린다.

            서버는 픽셀 크기를 재지 않는다. 비율이 어긋난 PNG 도 저장에는 성공하고 표시만 일그러지므로,
            비율은 export 단계에서 맞춰야 한다. 이미 올라간 정사각형 낙서는 그대로 두며 다시 저장할 때 교체된다.

            - `DOODLE-003` PNG 가 아니거나 크기를 넘음
            - `DOOR-001` 해당 문이 없음
            - `DOODLE-004` 차단 관계
            - `AD-006` 쓸 수 있는 보상형 광고 시청 기록이 없음. 콜백 지연이면 1초 간격으로 몇 번 재시도한다
            - `AD-008` 다른 기능이나 다른 문 주인을 위한 리워드
            - `AD-009` 이미 쓴 리워드
            """)
    ApiEntity<DoodleImageResponse> requestSaveDoodleImage(
            @ValidUUID String doorId,
            @Parameter(description = "합성이 끝난 낙서 PNG") MultipartFile doodleImage,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
