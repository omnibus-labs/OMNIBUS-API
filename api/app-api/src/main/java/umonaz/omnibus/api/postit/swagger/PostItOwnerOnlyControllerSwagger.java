package umonaz.omnibus.api.postit.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import umonaz.omnibus.api.postit.request.OwnerOnlyPurchaseRequest;
import umonaz.omnibus.api.postit.response.OwnerOnlyEligibilityResponse;
import umonaz.omnibus.api.postit.response.OwnerOnlyPurchaseResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "postIt", description = "포스트잇 API")
public interface PostItOwnerOnlyControllerSwagger {

    @Operation(
            description = "보상형 광고 시청을 받아 「문 주인에게만 공개」(visibleToPublic=false) 유료 권한 1회분을 적립한다.<br><br>"
                    + "<b>1회 소비형이다.</b> 적립한 권한은 비인연의 문에 owner-only 로 저장할 때 하나씩 쓰인다"
                    + "(생성 POST, 전체 공개 → owner-only 로 바꾸는 PATCH 모두 해당). "
                    + "인연의 문에 쓸 때는 무료라 차감되지 않는다.<br><br>"
                    + "<b>자격은 AdMob SSV 기록이 판정한다.</b> 광고를 띄울 때 SSV 옵션에 "
                    + "<code>userId</code>(로그인 UUID)와 <code>customData={\"purchaseType\":\"POSTIT_OWNER_ONLY\"}</code> 를 "
                    + "넣어야 한다. <b>targetUserId 는 넣지 않는다</b> — 이 권한은 어느 문에 쓸지 살 때 정해지지 않는다. "
                    + "Google 콜백이 이 요청보다 늦으면 AD-006(404)이 돌아오며, 리워드는 소비되지 않았으므로 "
                    + "1초 간격으로 몇 번 재시도하면 된다.<br><br>"
                    + "<b>paymentId 는 선택이며 멱등 키일 뿐이다.</b> 같은 값으로 다시 요청하면 권한을 새로 적립하지 않고 "
                    + "현재 잔여를 그대로 돌려준다(granted=false). 응답을 받지 못한 앱이 재시도해도 한 번의 시청이 두 번의 "
                    + "크레딧이 되지 않는다. 다른 사용자가 이미 쓴 값은 postIt-009(409)로 거절한다. "
                    + "이 값만으로는 권한이 적립되지 않는다 — 임의의 문자열(mock_*)은 omnibus.ad.ssv.required 가 켜진 환경에서 AD-006 이다.",
            summary = "「문 주인에게만 공개」 유료 권한 구매")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "권한 적립 성공(또는 같은 요청 식별자의 멱등 재시도)",
                content =
                        @Content(
                                schema = @Schema(implementation = OwnerOnlyPurchaseResponse.class),
                                examples =
                                        @ExampleObject(
                                                value =
                                                        """
                    {
                      "data": {
                        "granted": true,
                        "remainingCredits": 1
                      },
                      "success": true,
                      "error": null
                    }
                    """))),
        @ApiResponse(responseCode = "400", description = "요청 식별자 길이 초과, 또는 존재하지 않는 사용자(USER-003)"),
        @ApiResponse(responseCode = "403", description = "다른 기능을 위한 리워드(AD-008)"),
        @ApiResponse(responseCode = "404", description = "쓸 수 있는 보상형 광고 시청 기록이 없음(AD-006) — 콜백 지연이면 재시도한다"),
        @ApiResponse(responseCode = "409", description = "다른 사용자가 이미 쓴 요청 식별자(postIt-009), 이미 쓴 리워드(AD-009)")
    })
    ApiEntity<OwnerOnlyPurchaseResponse> requestPurchaseOwnerOnlyEntitlement(
            OwnerOnlyPurchaseRequest purchaseRequest, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "특정 문에 「문 주인에게만 공개」로 쓸 수 있는지 미리 확인한다. "
                    + "포스트잇 작성 화면을 열거나 공개 범위를 바꾸기 전에 부른다.<br><br>"
                    + "<b>canWriteOwnerOnly</b> 만 보면 저장 가능 여부를 알 수 있다(inyeon 또는 entitled). "
                    + "inyeon·entitled 를 함께 내려주는 것은 앱이 「왜 되는지」에 따라 다른 안내를 띄우기 때문이다 — "
                    + "인연이면 무료 안내, 비인연이고 권한이 없으면 구매 다이얼로그.<br><br>"
                    + "이 응답으로 저장을 건너뛰지는 않는다. 확인과 저장 사이에 다른 요청이 권한을 써 버릴 수 있어 "
                    + "최종 판정은 저장 시점에 한 번 더 한다. canWriteOwnerOnly=true 였는데 저장이 "
                    + "postIt-005(403)로 막히는 경우가 정상 흐름에 있다.",
            summary = "「문 주인에게만 공개」 작성 가능 여부 조회")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "조회 성공",
                content =
                        @Content(
                                schema = @Schema(implementation = OwnerOnlyEligibilityResponse.class),
                                examples =
                                        @ExampleObject(
                                                value =
                                                        """
                    {
                      "data": {
                        "canWriteOwnerOnly": false,
                        "inyeon": false,
                        "entitled": false,
                        "remainingCredits": 0
                      },
                      "success": true,
                      "error": null
                    }
                    """))),
        @ApiResponse(responseCode = "400", description = "targetUserId 형식 오류 또는 존재하지 않는 사용자(USER-003)")
    })
    ApiEntity<OwnerOnlyEligibilityResponse> requestCheckOwnerOnlyEligibility(
            @ValidUUID String targetUserId, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
