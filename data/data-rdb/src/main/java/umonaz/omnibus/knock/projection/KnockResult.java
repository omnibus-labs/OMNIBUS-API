package umonaz.omnibus.knock.projection;

import java.util.UUID;
import umonaz.omnibus.knock.rdb.entity.Knock;

/**
 * 노크 실행 결과.
 *
 * @param knockNotificationId 만들어진 노크 id. 결제가 필요해 보내지 못했으면 없다
 * @param requiresPayment 무료 1회를 이미 썼다는 뜻. 앱은 이 값을 보고 결제 화면으로 넘긴다
 * @param blockedNoNotification 항상 false. 차단 사실을 노크한 쪽에 알리지 않기 위해 값을 채우지 않는다. 아래 설명 참고
 */
public record KnockResult(UUID knockNotificationId, boolean requiresPayment, boolean blockedNoNotification) {

    /**
     * 노크가 만들어졌다.
     *
     * <p>문 주인이 노크한 사람을 차단했더라도 이 응답은 달라지지 않는다. 차단 여부를 응답에 담으면 「나를 차단했는지」를 노크 한 번으로 알아낼 수 있어, 차단
     * 사실을 감추는 정책이 무너진다. 알림은 조회 시점에 차단을 보고 걸러진다.
     */
    public static KnockResult of(final Knock knock) {
        return new KnockResult(knock.getId(), false, false);
    }

    /** 오늘 무료 노크를 이미 썼다. 「추가 노크 1회」를 결제하면 같은 API 로 다시 보낼 수 있다. */
    public static KnockResult paymentRequired() {
        return new KnockResult(null, true, false);
    }
}
