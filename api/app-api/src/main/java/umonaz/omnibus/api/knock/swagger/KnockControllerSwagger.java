package umonaz.omnibus.api.knock.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.api.knock.request.KnockRequest;
import umonaz.omnibus.api.knock.response.KnockEligibilityResponse;
import umonaz.omnibus.api.knock.response.KnockNotificationResponse;
import umonaz.omnibus.api.knock.response.KnockResultResponse;
import umonaz.omnibus.api.knock.response.VisitAccessResponse;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.validator.ValidUUID;

@Tag(name = "knocks", description = "노크·방문 허가 API")
public interface KnockControllerSwagger {

    @Operation(
            description = "대상 한 명에 대해 오늘 무료 노크가 남았는지, 문 중앙 노크 UI(오버레이)를 열어도 되는지 내려준다."
                    + " 무료 1회는 노크한 사람 × 문 주인 × 날짜(KST 자정 기준) 당 한 번이다."
                    + " 「추가 노크 1회」가 오버레이 노출과 노크 전송을 한 결제로 묶은 단일 상품이라 두 값은 현재 항상 같다."
                    + " 자기 자신을 대상으로 하면 KNOCK-001 이다.",
            summary = "노크 가능 여부 조회")
    public ApiEntity<KnockEligibilityResponse> requestCheckKnockEligibility(
            @ValidUUID String targetUserId, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "노크를 보낸다. 무료와 유료를 한 엔드포인트로 받는다."
                    + " paymentId 를 비우면 무료 노크이고, 오늘 무료를 이미 썼으면 노크를 만들지 않고"
                    + " requiresPayment=true 로 응답한다. 무료 소진은 정상 흐름이라 에러로 내리지 않는다."
                    + " paymentId 를 보내면 「추가 노크 1회」로 보내는 노크이며, 같은 paymentId 로 다시 요청해도"
                    + " 노크는 하나만 남는다(멱등). 다른 사람이나 다른 대상에게 쓴 paymentId 는 KNOCK-006 으로 막는다."
                    + " <b>paymentId 는 「유료로 보낸다」는 신호와 멱등 키일 뿐, 무엇을 냈다는 증거가 아니다.</b>"
                    + " 자격은 AdMob SSV 기록이 판정한다 — 광고를 띄울 때 SSV 옵션에 userId(로그인 UUID)와"
                    + " customData={\"purchaseType\":\"KNOCK\",\"targetUserId\":\"…\"} 를 넣어야 하고,"
                    + " 서버가 그 둘로 아직 쓰지 않은 리워드를 찾아 1건 소비한다."
                    + " Google 콜백이 이 요청보다 늦으면 AD-006(404)이 돌아오며, 리워드는 소비되지 않았으므로"
                    + " 1초 간격으로 몇 번 재시도하면 된다. 임의의 문자열(mock_*)만으로는"
                    + " omnibus.ad.ssv.required 가 켜진 환경에서 노크가 만들어지지 않는다."
                    + " 자기 자신은 KNOCK-001, 없는 사용자는 USER-003 이다."
                    + " 문 주인이 노크한 사람을 차단했더라도 응답은 같다. 차단 사실은 노크한 쪽에 알리지 않으며,"
                    + " 해당 노크는 문 주인의 목록 조회 시점에 걸러진다.",
            summary = "노크 실행")
    public ApiEntity<KnockResultResponse> requestKnock(
            @Parameter(hidden = true) @LoginToken UUID loginUserId, KnockRequest knockRequest);

    @Operation(
            description = "문 주인이 받은 노크 목록을 최근 노크 순으로 내려준다."
                    + " 응답 기한(노크 후 24시간)이 지난 노크와, 문 주인이 차단한 사람의 노크는 빠진다."
                    + " 이미 허가한 노크도 응답 기한까지는 목록에 남으며, granted 로 구분한다."
                    + " granted=true 면 「허가됨」, false 면 「허가하기」다."
                    + " granted=true 인 항목의 grantedAt(허가 시각)·visitExpiresAt(방문 기한)은 값이 있고,"
                    + " 허가 전이면 둘 다 null 이다. occurredAt 은 허가 뒤에도 노크한 시각이고,"
                    + " expiresAt 은 응답 기한 그대로다."
                    + " 허가 여부의 기준은 서버라, 앱이 단말에 따로 적어 둘 필요가 없다."
                    + " knockNotificationId 로 허가 API 에 이어진다.",
            summary = "받은 노크 목록 조회")
    public ApiEntity<List<KnockNotificationResponse>> requestFindReceivedKnocks(
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "받은 노크에 방문을 허가한다. 문 주인만 호출할 수 있다."
                    + " 허가한 순간부터 24시간 동안 노크한 사람이 문을 열 수 있고, 응답의 userId 가 그 방문자다."
                    + " 응답은 받은 노크 목록과 같은 스키마라 granted=true, grantedAt, visitExpiresAt 이 함께 온다."
                    + " 내 노크가 아니면 KNOCK-005(403), 없으면 KNOCK-002(404),"
                    + " 응답 기한이 지났으면 KNOCK-003(410), 이미 허가했으면 KNOCK-004(409) 다.",
            summary = "방문 허가")
    public ApiEntity<KnockNotificationResponse> requestGrantVisit(
            @ValidUUID String knockNotificationId, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "노크한 사람이 받은 방문 허가 목록을 최근 허가 순으로 내려준다." + " 방문 기한이 지난 것은 빠진다. userId 는 방문할 문의 주인이다.",
            summary = "방문 허가 알림 목록 조회")
    public ApiEntity<List<KnockNotificationResponse>> requestFindVisitGrants(
            @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "노크 알림을 지운다. 받은 노크와 방문 허가 모두 이 API 로 지운다."
                    + " 알림 ID 가 곧 노크 ID 라 어느 쪽 목록에서 지우는지는 서버가 로그인 사용자로 판별하며,"
                    + " 지운 사람 쪽 목록에서만 빠진다. 이미 허가된 방문은 알림을 지워도 기한까지 유효하다."
                    + " 나와 무관한 알림은 KNOCK-005(403), 없으면 KNOCK-002(404) 다.",
            summary = "노크 알림 삭제")
    public ApiEntity<Void> requestDeleteKnockNotification(
            @ValidUUID String knockNotificationId, @Parameter(hidden = true) @LoginToken UUID loginUserId);

    @Operation(
            description = "특정 문에 대해 노크로 받은 방문 허가가 아직 살아 있는지와 남은 시간(초)을 내려준다."
                    + " 문 주인이 정한 방문 권한을 보는 방 입장 판단 API"
                    + "(GET /api/rooms/{targetUserId}/entry-eligibility)와는 다른 값이니 함께 봐야 한다.",
            summary = "방문 가능 여부 조회")
    public ApiEntity<VisitAccessResponse> requestCheckVisitAccess(
            @ValidUUID String doorOwnerUserId, @Parameter(hidden = true) @LoginToken UUID loginUserId);
}
