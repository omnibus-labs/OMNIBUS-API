package umonaz.omnibus.api.ad.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import umonaz.omnibus.response.ApiEntity;

@Tag(name = "door-ads", description = "전단지(광고지) API")
public interface AdMobSsvControllerSwagger {

    @Operation(
            description = "AdMob 보상형 광고의 서버 사이드 검증(SSV) 콜백을 받는다."
                    + " <b>Google 서버가 부르는 엔드포인트이며 앱이 직접 호출하지 않는다.</b>"
                    + " AdMob 콘솔의 보상형 ad unit 설정에 이 URL 을 등록하면 리워드가 지급될 때마다 Google 이 호출한다."
                    + "\n\n<b>등록할 URL</b> — `{환경별 API base URL}/api/admob/rewarded/ssv`"
                    + " (예: `https://api.example.com/api/admob/rewarded/ssv`)."
                    + " 쿼리 파라미터는 Google 이 붙이므로 URL 에는 경로만 넣는다."
                    + "\n\n<b>인증</b> — 로그인 토큰이 없다. 요청에 실린 `signature` 가 인증을 대신한다."
                    + " Google 공개키(gstatic.com/admob/reward/verifier-keys.json)로 ECDSA/SHA-256 검증을 하고,"
                    + " 통과한 콜백만 기록한다. 서명 검증에 실패한 콜백은 <b>저장하지 않고</b> AD-010(403) 이다."
                    + " 인증 없는 경로라 실패한 것까지 남기면 누구나 기록을 무한히 불릴 수 있기 때문이다."
                    + "\n\n<b>멱등</b> — 같은 transaction_id 가 다시 오면 새로 저장하지 않고 200 으로 답한다."
                    + " Google 은 응답을 받지 못하면 같은 콜백을 다시 보낸다."
                    + "\n\n<b>앱이 맞춰야 하는 값</b> — RewardedAd 를 load 할 때 ServerSideVerificationOptions 에"
                    + " `userId` = 로그인 사용자 UUID, `customData` = `{\"doorAdId\":\"<uuid>\",\"deleteSource\":\"MY_DOOR|FEED\"}`"
                    + " 를 넣는다. 서버는 customData 에서 대상 전단지를 읽어 두었다가, 삭제 요청이 같은 전단지를 가리킬 때만 통과시킨다."
                    + " 두 값이 없거나 형식이 어긋나면 콜백은 기록되지만 그 리워드로는 전단지를 지울 수 없다(AD-007 / AD-008)."
                    + "\n\n<b>순서</b> — 이 콜백이 앱의 DELETE 보다 먼저 도착해야 한다. 늦으면 DELETE 가 AD-006(404) 이므로"
                    + " 앱이 잠시 뒤 같은 요청을 다시 보낸다.",
            summary = "AdMob SSV 콜백 수신 (Google → 서버)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "검증 성공 후 기록 (또는 이미 기록된 콜백)"),
        @ApiResponse(responseCode = "400", description = "transaction_id / signature / key_id 누락"),
        @ApiResponse(responseCode = "403", description = "서명 검증 실패 (AD-010)"),
        @ApiResponse(
                responseCode = "500",
                description = "Google 공개키를 받아 오지 못해 검증 자체를 하지 못함." + " 서명 실패와 구분해 5xx 로 답하는 것은 Google 이 다시 보내게 하기 위해서다")
    })
    ApiEntity<Void> requestRecordRewardedAdSsv(
            @Parameter(description = "Google SSV ad_unit") String adUnit,
            @Parameter(description = "Google SSV reward_amount") Integer rewardAmount,
            @Parameter(description = "Google SSV reward_item") String rewardItem,
            @Parameter(description = "Google SSV timestamp (epoch milliseconds)") Long timestamp,
            @Parameter(description = "Google SSV transaction_id. 앱이 전단지 삭제 요청에 그대로 실어 보낸다") String transactionId,
            @Parameter(description = "Google SSV user_id. 앱이 넣은 로그인 사용자 UUID") String userId,
            @Parameter(description = "Google SSV custom_data. {\"doorAdId\":\"...\",\"deleteSource\":\"...\"}")
                    String customData,
            @Parameter(description = "Google SSV signature (base64url)") String signature,
            @Parameter(description = "Google SSV key_id") String keyId,
            @Parameter(hidden = true) HttpServletRequest httpRequest);
}
