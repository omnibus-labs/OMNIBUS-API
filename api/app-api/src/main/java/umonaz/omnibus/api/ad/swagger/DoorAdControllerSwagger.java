package umonaz.omnibus.api.ad.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import umonaz.omnibus.api.ad.request.DoorAdDeleteRequest;
import umonaz.omnibus.api.ad.response.DoorAdDeleteResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "door-ads", description = "전단지(광고지) API")
public interface DoorAdControllerSwagger {

    @Operation(
            description = "문에 붙어 있는 전단지 한 장을 지운다."
                    + " 로그인한 사용자면 누구나 지울 수 있다 — 내 문이든, 피드에서 본 남의 문이든 같다."
                    + " 앱은 보상형 광고를 끝까지 본 뒤(AdMob RewardedAd onUserEarnedReward) 이 API 를 부른다."
                    + " 서버는 1차에서 그 사실을 검증하지 않는다. AdMob SSV 를 붙이기 전에는 검증할 수단이 없고,"
                    + " 검증하는 척하면 광고를 실제로 본 사용자만 막히기 때문이다."
                    + " rewardedAdCompleted 는 기록용이며 삭제 가부를 가르지 않는다."
                    + "\n\n본문은 통째로 생략할 수 있다. deleteSource 는 어느 화면에서 지웠는지에 대한 통계값이고,"
                    + " MY_DOOR / FEED 가 아닌 값을 보내면 AD-004(400) 다. 오타를 조용히 버리면 기록만 비어 간다."
                    + "\n\n지운 뒤에는 문 조회 응답의 ads[] 에서 빠진다. 행 자체는 이력으로 남는다."
                    + " 없는 전단지는 AD-001(404), 이미 지워진 전단지는 AD-002(409) 다."
                    + " 두 사람이 같은 전단지를 두고 각각 광고를 보고 오면 나중에 도착한 쪽이 409 를 받으므로,"
                    + " 그때는 문을 새로 고쳐 화면에서 지우면 된다."
                    + "\n\n차단 관계는 이 API 에서 확인하지 않는다. 차단하면 문 자체가 피드에 뜨지 않아"
                    + " 전단지 ID 를 얻을 경로가 없고, 여기서 한 번 더 막으면 차단 사실이 응답 차이로 새어 나간다.",
            summary = "전단지 삭제")
    public ApiEntity<DoorAdDeleteResponse> requestDeleteDoorAd(
            @ValidUUID String adId,
            DoorAdDeleteRequest doorAdDeleteRequest,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
