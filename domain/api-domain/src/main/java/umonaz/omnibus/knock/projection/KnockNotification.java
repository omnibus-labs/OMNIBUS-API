package umonaz.omnibus.knock.projection;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.knock.rdb.entity.Knock;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 노크에서 생기는 알림 한 건.
 *
 * <p>받은 노크(문 주인)와 방문 허가(방문자)를 같은 모양으로 담는다. 두 화면이 그리는 것은 「누가 · 언제 · 언제까지」로 같고, 다른 것은 상대가 어느 쪽인지와
 * 어떤 기한을 보는지뿐이다. 응답 스키마를 하나로 두면 클라이언트도 통합 알림 목록에서 한 가지 모델만 쓴다.
 *
 * <p>엔티티를 그대로 컨트롤러까지 올리지 않는다. {@code open-in-view: false} 라 트랜잭션이 끝난 뒤 LAZY 연관(프로필 이미지)을 건드리면 응답
 * 직렬화 시점에 터진다.
 *
 * <p>허가 상태({@link #grantedAt} · {@link #visitExpiresAt})는 어느 화면이든 함께 싣는다. 받은 노크 목록은 허가한 노크도 응답 기한까지
 * 남겨 두므로, 이 값이 없으면 클라이언트가 「허가하기」와 「허가됨」을 가릴 수 없다. 앱이 허가한 id 를 단말에 적어 두고 보정하면 기기를 바꾸거나 캐시를 지운
 * 순간 다시 어긋난다. 허가 여부의 기준은 서버 한 곳이어야 한다.
 *
 * @param knockId 노크 id. 알림 id 이자 허가·삭제 API 의 경로 값이다
 * @param userId 상대 사용자 id. 받은 노크는 노크한 사람, 방문 허가는 문 주인
 * @param name 상대 이름. 문 주인이 누구의 노크인지 알아야 허가 여부를 정할 수 있어 마스킹하지 않는다
 * @param userCode 회원가입 고유번호
 * @param profileImageUrl 프로필 이미지 URL. 설정하지 않았으면 없다
 * @param occurredAt 사건 시각. 받은 노크는 노크한 시각, 방문 허가는 허가된 시각
 * @param expiresAt 기한. 받은 노크는 응답 기한, 방문 허가는 방문 기한
 * @param grantedAt 문 주인이 방문을 허가한 시각. 아직 허가하지 않았으면 없다
 * @param visitExpiresAt 방문 유효 기한. 아직 허가하지 않았으면 없다
 */
public record KnockNotification(
        UUID knockId,
        UUID userId,
        String name,
        String userCode,
        String profileImageUrl,
        LocalDateTime occurredAt,
        LocalDateTime expiresAt,
        LocalDateTime grantedAt,
        LocalDateTime visitExpiresAt) {

    /** 문 주인이 보는 「받은 노크」. */
    public static KnockNotification received(final Knock knock) {
        return of(knock, knock.getKnocker(), knock.getKnockedAt(), knock.getExpiresAt());
    }

    /** 방문자가 보는 「방문 허가」. */
    public static KnockNotification visitGranted(final Knock knock) {
        return of(knock, knock.getDoorOwner(), knock.getGrantedAt(), knock.getVisitExpiresAt());
    }

    /** 문 주인이 허가를 누른 직후 돌려받는 결과. 상대는 방문하게 될 사람이다. */
    public static KnockNotification grantIssued(final Knock knock) {
        return of(knock, knock.getKnocker(), knock.getGrantedAt(), knock.getVisitExpiresAt());
    }

    private static KnockNotification of(
            final Knock knock, final Users counterpart, final LocalDateTime occurredAt, final LocalDateTime expiresAt) {
        return new KnockNotification(
                knock.getId(),
                counterpart.getId(),
                counterpart.getName(),
                counterpart.getUserCode(),
                Objects.isNull(counterpart.getImage())
                        ? null
                        : counterpart.getImage().getFullURI(),
                occurredAt,
                expiresAt,
                knock.getGrantedAt(),
                knock.getVisitExpiresAt());
    }
}
