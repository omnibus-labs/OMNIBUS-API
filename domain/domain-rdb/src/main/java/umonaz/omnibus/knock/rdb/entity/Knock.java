package umonaz.omnibus.knock.rdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.knock.exception.KnockAlreadyGrantedException;
import umonaz.omnibus.knock.exception.KnockExpiredException;
import umonaz.omnibus.knock.exception.KnockNotOwnedException;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.utils.KstTime;

/**
 * 노크 엔티티. 노크 · 문 주인이 받는 노크 알림 · 방문 허가를 한 행으로 담는다.
 *
 * <p>셋을 따로 두면 클라이언트가 받은 알림 id 와 허가 API 가 요구하는 노크 id 가 어긋나, 알림에서 「허가」를 누를 때 매핑 테이블을 한 번 더 타야
 * 한다. 같은 사건의 단계일 뿐이므로 한 행에 둔다. 보는 사람에 따라 이름만 달라진다.
 *
 * <ul>
 *   <li>문 주인이 보면 「받은 노크」 — 상대는 {@link #knocker}, 만료는 {@link #expiresAt}
 *   <li>방문자가 보면 「방문 허가」 — 상대는 {@link #doorOwner}, 만료는 {@link #visitExpiresAt}
 * </ul>
 *
 * <p>이 엔티티가 다루는 시각은 모두 KST 벽시계다. 무료 노크가 KST 자정에 초기화되므로 날짜와 만료 시각의 기준이 갈리면 자정 근처에서 판정이 어긋난다.
 * 시각을 만드는 쪽이 {@link #KNOCK_ZONE} 으로 맞춘 {@link ZonedDateTime} 을 넘긴다.
 */
@Entity
@Table(
        name = "knocks",
        schema = "omnibus",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_knocks_free_daily",
                    columnNames = {"knocker_user_id", "door_owner_user_id", "free_knocked_on"}),
            @UniqueConstraint(
                    name = "uk_knocks_payment",
                    columnNames = {"payment_id"})
        })
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 10)
@Builder(toBuilder = true)
public class Knock extends BasicTime {

    /** 무료 노크 1회를 세는 하루의 기준. 앱이 「오늘」이라고 표시하는 날과 같아야 한다. */
    public static final ZoneId KNOCK_ZONE = KstTime.ZONE;

    /** 문 주인이 노크에 응답할 수 있는 시간. 지나면 허가할 수 없고 목록에서도 빠진다. */
    public static final Duration RESPONSE_WINDOW = Duration.ofHours(24);

    /** 허가받은 방문자가 문을 열 수 있는 시간. 허가 시점부터 센다. */
    public static final Duration VISIT_WINDOW = Duration.ofHours(24);

    /** 결제 식별자 길이 상한. 컬럼 정의와 같은 값이다. */
    public static final int MAX_PAYMENT_ID_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "knock_id")
    private UUID id;

    /** 노크한 사람. 허가가 떨어지면 방문자가 된다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "knocker_user_id", referencedColumnName = "id", nullable = false)
    private Users knocker;

    /** 노크를 받은 문의 주인. 허가 여부를 정하는 쪽이다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "door_owner_user_id", referencedColumnName = "id", nullable = false)
    private Users doorOwner;

    /**
     * 무료 노크로 쓴 날(KST). 유료 노크는 비어 있다.
     *
     * <p>유료 노크를 NULL 로 두는 것은 uk_knocks_free_daily 때문이다. MySQL 유니크 키는 NULL 을 중복으로 보지 않으므로,
     * 무료는 하루 한 행으로 막히고 유료는 같은 날 몇 번이든 들어간다. 키 하나로 두 규칙이 동시에 선다.
     */
    @Column(name = "free_knocked_on")
    private LocalDate freeKnockedOn;

    /** 「추가 노크 1회」 결제 식별자. 무료 노크는 비어 있다. 같은 값으로 두 번 오면 노크를 새로 만들지 않는다. */
    @Column(name = "payment_id", length = MAX_PAYMENT_ID_LENGTH)
    private String paymentId;

    /** 문 주인의 응답 기한. 노크 시각 + {@link #RESPONSE_WINDOW}. */
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    /** 문 주인이 방문을 허가한 시각. 아직 응답이 없으면 비어 있다. */
    @Column(name = "granted_at")
    private LocalDateTime grantedAt;

    /** 방문 유효 기한. 허가 시각 + {@link #VISIT_WINDOW}. */
    @Column(name = "visit_expires_at")
    private LocalDateTime visitExpiresAt;

    /** 노크한 쪽이 방문 허가 알림을 지운 시각. 행은 남기고 그쪽 목록에서만 뺀다. */
    @Column(name = "knocker_deleted_at")
    private LocalDateTime knockerDeletedAt;

    /** 문 주인이 받은 노크 알림을 지운 시각. */
    @Column(name = "owner_deleted_at")
    private LocalDateTime ownerDeletedAt;

    /** 하루 한 번 쓰는 무료 노크. */
    public static Knock free(final Users knocker, final Users doorOwner, final ZonedDateTime now) {
        return knock(knocker, doorOwner, now).freeKnockedOn(now.toLocalDate()).build();
    }

    /** 무료를 소진한 뒤 「추가 노크 1회」를 결제하고 보내는 노크. */
    public static Knock paid(
            final Users knocker, final Users doorOwner, final String paymentId, final ZonedDateTime now) {
        return knock(knocker, doorOwner, now).paymentId(paymentId).build();
    }

    private static KnockBuilder knock(final Users knocker, final Users doorOwner, final ZonedDateTime now) {
        return Knock.builder()
                .knocker(knocker)
                .doorOwner(doorOwner)
                .expiresAt(now.toLocalDateTime().plus(RESPONSE_WINDOW));
    }

    /** 노크한 시각. 만료 시각에서 응답 시간을 되돌려 얻는다. 감사 컬럼(CREATED_AT)과 달리 저장 전에도 값이 있다. */
    public LocalDateTime getKnockedAt() {
        return expiresAt.minus(RESPONSE_WINDOW);
    }

    public boolean isKnocker(final UUID userId) {
        return knocker.getId().equals(userId);
    }

    public boolean isDoorOwner(final UUID userId) {
        return doorOwner.getId().equals(userId);
    }

    public boolean isGranted() {
        return Objects.nonNull(grantedAt);
    }

    public boolean isExpired(final ZonedDateTime now) {
        return !expiresAt.isAfter(now.toLocalDateTime());
    }

    /**
     * 문 주인이 방문을 허가한다.
     *
     * <p>남의 노크(403) → 만료(410) → 이미 허가(409) 순으로 본다. 권한을 먼저 보는 것은 남의 알림 id 를 넣어 본 사람에게 그 알림이 만료됐는지
     * 허가됐는지 알려 주지 않기 위해서다.
     */
    public void grantBy(final UUID doorOwnerUserId, final ZonedDateTime now) {
        if (!isDoorOwner(doorOwnerUserId)) {
            throw new KnockNotOwnedException();
        }
        if (isExpired(now)) {
            throw new KnockExpiredException();
        }
        if (isGranted()) {
            throw new KnockAlreadyGrantedException();
        }

        this.grantedAt = now.toLocalDateTime();
        this.visitExpiresAt = this.grantedAt.plus(VISIT_WINDOW);
    }

    /**
     * 알림을 지운다. 지운 사람 쪽 목록에서만 빠진다.
     *
     * <p>행을 지우지 않는 것은 무료 1회 판정과 방문 가능 여부가 같은 행을 보기 때문이다. 문 주인이 알림을 치웠다고 이미 허가한 방문이 끊기면 안 된다.
     */
    public void deleteBy(final UUID userId, final ZonedDateTime now) {
        if (isDoorOwner(userId)) {
            this.ownerDeletedAt = now.toLocalDateTime();
            return;
        }
        if (isKnocker(userId)) {
            this.knockerDeletedAt = now.toLocalDateTime();
            return;
        }
        throw new KnockNotOwnedException();
    }
}
