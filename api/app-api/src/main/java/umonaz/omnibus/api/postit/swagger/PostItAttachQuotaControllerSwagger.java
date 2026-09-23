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
import umonaz.omnibus.api.postit.request.PostItAttachPurchaseRequest;
import umonaz.omnibus.api.postit.response.PostItAttachEligibilityResponse;
import umonaz.omnibus.api.postit.response.PostItAttachPurchaseResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "postIt", description = "포스트잇 API")
public interface PostItAttachQuotaControllerSwagger {

    @Operation(
            description = "특정 문에 지금 포스트잇을 남길 수 있는지(일일 작성 한도) 미리 확인한다. "
                    + "포스트잇 작성 화면을 열거나 저장하기 전에 부른다.<br><br>"
                    + "<b>정책</b> — 비인연은 문 주인 한 명당 KST 하루 1회 무료, 그 뒤로는 그 문에 산 크레딧만큼 더 쓸 수 있다. "
                    + "인연이면 한도가 없다. 무료는 KST 자정에 돌아오고, 크레딧은 만료되지 않으며 무료를 다 쓴 뒤에만 차감된다.<br><br>"
                    + "<b>canAttach</b> 만 보면 저장 가능 여부를 알 수 있다. 나머지 값은 안내 문구(인연 무제한·오늘 무료 n회·보유 크레딧 n회)를 "
                    + "그리는 근거다. canAttach=false 면 「1회당 1,000원」 구매 다이얼로그를 띄운다.<br><br>"
                    + "이 호출은 필수가 아니다. 저장(POST /api/postIt/by-user/{id})이 같은 규칙으로 따로 판정한다. "
                    + "확인과 저장 사이에 다른 기기에서 기회를 써 버릴 수 있어 canAttach=true 였는데 저장이 postIt-010 으로 막히는 경우가 "
                    + "정상 흐름에 있다. 한도만 보므로 차단(postIt-008)·공개 범위 권한(postIt-005)은 이 답에 들어 있지 않다.",
            summary = "포스트잇 작성 가능 여부(일일 한도) 조회")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "조회 성공",
                content =
                        @Content(
                                schema = @Schema(implementation = PostItAttachEligibilityResponse.class),
                                examples =
                                        @ExampleObject(
                                                value =
                                                        """
                    {
                      "data": {
                        "canAttach": false,
                        "inyeon": false,
                        "freeRemainingToday": 0,
                        "paidCreditsRemaining": 0
                      },
                      "success": true,
                      "error": null
                    }
                    """))),
        @ApiResponse(responseCode = "400", description = "targetUserId 누락·형식 오류 또는 존재하지 않는 사용자(USER-003)"),
        @ApiResponse(responseCode = "403", description = "자기 자신의 문(postIt-002)")
    })
    ApiEntity<PostItAttachEligibilityResponse> requestCheckAttachEligibility(
            @ValidUUID String targetUserId, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "인앱 결제 성공을 받아 특정 문에 쓸 「추가 작성 1회」 크레딧을 적립한다.<br><br>"
                    + "<b>크레딧은 targetUserId 의 문에만 쓸 수 있다.</b> 적립만 하고 포스트잇은 만들지 않으므로, "
                    + "postIt-010 을 받았던 저장을 같은 본문으로 다시 보내야 한다. 무료가 남아 있어도 적립되고, 무료를 먼저 쓴 뒤에 차감된다.<br><br>"
                    + "같은 paymentId 로 다시 요청하면 새로 적립하지 않고 현재 잔여를 그대로 돌려준다(멱등, granted=false). "
                    + "다른 사용자, 또는 같은 사용자라도 다른 문에 이미 쓴 paymentId 는 postIt-009(409)로 거절한다.<br><br>"
                    + "<b>현재 결제 자체는 검증하지 않는다.</b> PG·스토어 영수증 연동이 없어 paymentId 를 멱등 키로만 쓰므로 "
                    + "임의의 문자열(예: mock_*)로도 적립된다. 앱의 목업 구매와 dev·staging QA 가 이 경로를 쓴다.<br><br>"
                    + "「문 주인에게만 공개」 권한은 이 API 가 아니라 POST /api/postIt/owner-only/purchase 로 산다.",
            summary = "포스트잇 「추가 작성 1회」 크레딧 구매")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "크레딧 적립 성공(또는 같은 결제 식별자의 멱등 재시도)",
                content =
                        @Content(
                                schema = @Schema(implementation = PostItAttachPurchaseResponse.class),
                                examples =
                                        @ExampleObject(
                                                value =
                                                        """
                    {
                      "data": {
                        "granted": true,
                        "paidCreditsRemaining": 1
                      },
                      "success": true,
                      "error": null
                    }
                    """))),
        @ApiResponse(
                responseCode = "400",
                description = "targetUserId·paymentId·productType 누락이나 형식 오류, 존재하지 않는 사용자(USER-003)"),
        @ApiResponse(responseCode = "403", description = "자기 자신의 문(postIt-002)"),
        @ApiResponse(responseCode = "409", description = "다른 사용자나 다른 문에 이미 쓴 결제 식별자(postIt-009)")
    })
    ApiEntity<PostItAttachPurchaseResponse> requestPurchaseExtraAttach(
            PostItAttachPurchaseRequest purchaseRequest, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
