package umonaz.omnibus.api.ad.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
                    + "\n\n<b>보상형 광고를 실제로 봤다는 사실이 있어야 한다.</b>"
                    + " 예전에는 앱이 보낸 rewardedAdCompleted 를 그대로 믿었는데, 그 값은 앱이 만드는 boolean 이라"
                    + " 광고를 보지 않고도 실을 수 있었다. 이제는 Google 이 서명해 보낸 SSV 기록"
                    + " (GET /api/admob/rewarded/ssv 로 수신)이 있어야 하고, <b>기록 하나당 삭제 한 번</b>이다."
                    + "\n\n앱 흐름 — RewardedAd 를 load 할 때 ServerSideVerificationOptions 에"
                    + " userId(로그인 UUID)와 customData(`{\"doorAdId\":\"<uuid>\",\"deleteSource\":\"MY_DOOR|FEED\"}`)를 넣고,"
                    + " 광고 dismiss 후 이 API 를 부르기만 하면 된다."
                    + " <b>앱은 rewardTransactionId 를 보내지 않는다</b> — AdMob 은 그 값을 서버 SSV 콜백으로만 보내며"
                    + " 클라이언트 SDK(onUserEarnedReward)에는 내려주지 않는다."
                    + " 서버가 로그인 사용자와 대상 전단지로 쓸 수 있는 리워드를 찾아 소비한다."
                    + " Google 콜백이 이 요청보다 늦게 도착하면 아직 찾을 것이 없어 AD-006(404) 이므로,"
                    + " 잠시 뒤 같은 요청을 다시 보내면 된다(예: 1초 간격 3회)."
                    + "\n\n리워드는 사용자와 전단지에 함께 묶인다. 광고를 띄울 때 userId 나 customData.doorAdId 를 넣지 않으면"
                    + " 콜백은 기록되지만 서버가 그 리워드를 찾지 못해 AD-006 이 된다."
                    + " 이미 쓴 리워드는 AD-009(409) 다. 삭제가 실패하면 리워드도 소비되지 않으므로 그대로 다시 시도할 수 있다."
                    + "\n\n<b>local·dev</b> 에서는 서버 설정(omnibus.ad.ssv.required=false)으로 이 검증을 끌 수 있다."
                    + " 끈 환경에서는 쓸 리워드가 없어도 지워지지만, 있으면 그대로 소비한다."
                    + " 기본값은 켜짐이므로 설정을 주지 않은 환경은 필수다."
                    + "\n\n본문의 deleteSource 는 어느 화면에서 지웠는지에 대한 통계값이고,"
                    + " MY_DOOR / FEED 가 아닌 값을 보내면 AD-004(400) 다. 오타를 조용히 버리면 기록만 비어 간다."
                    + " 광고를 띄울 때 customData 에 적은 값과 달라도 막지 않는다."
                    + "\n\n지운 뒤에는 문 조회 응답의 ads[] 에서 빠진다. 행 자체는 이력으로 남는다."
                    + " 없는 전단지는 AD-001(404), 이미 지워진 전단지는 AD-002(409) 다."
                    + " 두 사람이 같은 전단지를 두고 각각 광고를 보고 오면 나중에 도착한 쪽이 409 를 받으므로,"
                    + " 그때는 문을 새로 고쳐 화면에서 지우면 된다."
                    + "\n\n차단 관계는 이 API 에서 확인하지 않는다. 차단하면 문 자체가 피드에 뜨지 않아"
                    + " 전단지 ID 를 얻을 경로가 없고, 여기서 한 번 더 막으면 차단 사실이 응답 차이로 새어 나간다.",
            summary = "전단지 삭제 (보상형 광고 SSV 검증)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "삭제 성공"),
        @ApiResponse(responseCode = "400", description = "지원하지 않는 삭제 경로(AD-004)"),
        @ApiResponse(
                responseCode = "403",
                description = "남의 보상형 광고 시청 기록(AD-007), 다른 전단지를 위한 기록(AD-008),"
                        + " 서명이 검증되지 않은 기록(AD-010)."
                        + " 앱이 rewardTransactionId 를 보내지 않는 정상 흐름에서는 셋 다 나오지 않는다 —"
                        + " 서버가 찾는 단계에서 이미 걸러지기 때문이다"),
        @ApiResponse(
                responseCode = "404",
                description = "전단지 없음(AD-001)," + " 또는 쓸 수 있는 보상형 광고 시청 기록 없음(AD-006 — SSV 콜백이 아직 도착하지 않은 경우 포함)"),
        @ApiResponse(responseCode = "409", description = "이미 삭제된 전단지(AD-002), 또는 이미 사용된 보상형 광고 시청 기록(AD-009)")
    })
    public ApiEntity<DoorAdDeleteResponse> requestDeleteDoorAd(
            @ValidUUID String adId,
            DoorAdDeleteRequest doorAdDeleteRequest,
            @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
