package umonaz.omnibus.postit.domain.model.entity;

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
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.utils.KstTime;

/**
 * 비인연이 남의 문에 포스트잇을 남길 수 있는 1회분. 한 행이 작성 한 번이다.
 *
 * <p>두 종류가 같은 행 모양을 쓴다. 노크({@code Knock})가 무료·유료 노크를 한 테이블에 두는 것과 같은 방식이다.
 *
 * <ul>
 *   <li><b>무료</b> — 그날 이 문에 처음 쓸 때 만들어지고 곧바로 소비된다. {@link #freeAttachedOn} 에 KST 날짜가 들어간다
 *   <li><b>유료</b> — 결제로 적립되고, 무료를 다 쓴 날 이 문에 쓸 때 소비된다. {@link #paymentId} 가 들어간다
 * </ul>
 *
 * <p>「오늘 무료를 썼는가」를 포스트잇 행에서 세지 않고 따로 남기는 것은 포스트잇이 hard delete 이기 때문이다. 포스트잇으로 세면
 * 쓰고 지우고 다시 쓰는 것으로 무료가 되살아나고, 문 주인이 지워도 작성자의 무료가 돌아온다. 한 번 쓴 기회는 지워도 쓴 것이다.
 *
 * <p>크레딧은 <b>문 하나에 묶인다.</b> 앱이 「이 문에 1회 더」로 팔고({@code paidCreditsByDoor}), 결제가 일어나는 자리도 특정 문의
 * 한도 초과 다이얼로그다. 계정 공통으로 두면 A 의 문에서 산 크레딧이 B 의 문에 먼저 쓰여 A 에 다시 막히는 일이 생긴다.
 *
 * <p>이 엔티티의 날짜·시각은 모두 KST 벽시계다. 무료가 KST 자정에 초기화되므로 기준이 갈리면 자정 근처에서 판정이 어긋난다.
 */
@Entity
@Table(
        name = "postit_attach_credits",
        schema = "omnibus",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_postit_attach_free_daily",
                    columnNames = {"author_user_id", "door_owner_user_id", "free_attached_on"}),
            @UniqueConstraint(
                    name = "uk_postit_attach_payment",
                    columnNames = {"payment_id"})
        })
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 20)
@Builder(toBuilder = true)
public class PostItAttachCredit extends BasicTime {

    /** 무료 1회를 세는 하루의 기준. 노크와 같은 KST 자정이다. */
    public static final ZoneId QUOTA_ZONE = KstTime.ZONE;

    /** 결제 식별자 길이 상한. 컬럼 정의와 같은 값이다. */
    public static final int MAX_PAYMENT_ID_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "credit_id")
    private UUID id;

    /** 포스트잇을 남기는 사람. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "author_user_id", referencedColumnName = "id", nullable = false)
    private Users author;

    /** 포스트잇이 붙는 문의 주인. 무료 1회와 크레딧이 이 사람 기준으로 갈린다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "door_owner_user_id", referencedColumnName = "id", nullable = false)
    private Users doorOwner;

    /**
     * 무료로 쓴 날(KST). 유료 크레딧은 비어 있다.
     *
     * <p>유료를 NULL 로 두는 것은 uk_postit_attach_free_daily 때문이다. 유니크 키는 NULL 을 중복으로 보지 않으므로 무료는 하루
     * 한 행으로 막히고 유료는 몇 개든 들어간다. {@code knocks.free_knocked_on} 과 같은 방식이다.
     */
    @Column(name = "free_attached_on")
    private LocalDate freeAttachedOn;

    /** 「추가 작성 1회」 결제 식별자. 무료는 비어 있다. 같은 값으로 두 번 적립하지 않는다. */
    @Column(name = "payment_id", length = MAX_PAYMENT_ID_LENGTH)
    private String paymentId;

    /** 이 1회분을 쓴 시각. 무료는 만들 때 찍히고, 유료는 쓰기 전까지 비어 있다. */
    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    /** 오늘 이 문에 쓰는 무료 1회. 쓰는 순간 만들어지므로 소비된 상태로 태어난다. */
    public static PostItAttachCredit freeUsed(final Users author, final Users doorOwner, final ZonedDateTime now) {
        return PostItAttachCredit.builder()
                .author(author)
                .doorOwner(doorOwner)
                .freeAttachedOn(now.toLocalDate())
                .consumedAt(now.toLocalDateTime())
                .build();
    }

    /** 결제로 적립하는 「이 문에 1회 더」. */
    public static PostItAttachCredit purchased(final Users author, final Users doorOwner, final String paymentId) {
        return PostItAttachCredit.builder()
                .author(author)
                .doorOwner(doorOwner)
                .paymentId(paymentId)
                .build();
    }

    public boolean isConsumed() {
        return Objects.nonNull(consumedAt);
    }

    /** 이 결제가 같은 사람이 같은 문에 산 것인지. 멱등 재시도와 남의 결제 재사용을 가른다. */
    public boolean isPurchaseOf(final UUID authorUserId, final UUID doorOwnerUserId) {
        return Objects.nonNull(author)
                && Objects.nonNull(doorOwner)
                && Objects.equals(author.getId(), authorUserId)
                && Objects.equals(doorOwner.getId(), doorOwnerUserId);
    }

    /**
     * 이 1회분을 쓴다.
     *
     * <p>이미 쓴 것은 다시 쓰지 않는다. 차감 대상은 잠금을 걸고 가져오지만 잠금을 놓쳐 같은 행이 두 번 오는 경우까지 여기서 막는다.
     * 값을 덮어쓰면 결제 한 건으로 두 번 쓴다.
     *
     * @return 이번 호출로 소비되었으면 true, 이미 소비된 것이면 false
     */
    public boolean consume(final LocalDateTime now) {
        if (isConsumed()) {
            return false;
        }
        this.consumedAt = now;
        return true;
    }
}
