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
import java.time.LocalDateTime;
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

/**
 * 「문 주인에게만 공개」(visibleToPublic=false) 1회분 유료 권한.
 *
 * <p>결제 한 건이 한 행이고, 그 행을 한 번 쓰면 {@link #consumedAt} 이 찍힌다. 남은 횟수는
 * {@code consumedAt IS NULL} 인 행의 수다. 사용자 한 명에 잔액 컬럼 하나를 두지 않은 이유는 두 가지다.
 *
 * <ul>
 *   <li>이력 — 언제 사서 언제 썼는지가 행으로 남는다. 잔액만 두면 CS·환불 문의에 답할 근거가 없다
 *   <li>동시성 — 잔액은 읽고 빼서 다시 쓰는 값이라 요청이 겹치면 갱신이 덮인다. 행은 겹칠 자리가 없다
 * </ul>
 *
 * <p>1회 소비형(A안)이다. 앱이 「1회당 1,000원」으로 파는 상품이라 저장 1회마다 한 행이 닫힌다.
 * 기간·영구형이었다면 만료 시각을 두고 소비를 하지 않았을 것이다.
 */
@Entity
@Table(
        name = "postit_owner_only_entitlements",
        schema = "omnibus",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_postit_owner_only_payment",
                        columnNames = {"payment_id"}))
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "id", callSuper = false)
@Getter
@BatchSize(size = 20)
@Builder(toBuilder = true)
public class OwnerOnlyEntitlement extends BasicTime {

    /** 결제 식별자 길이 상한. 컬럼 정의와 같은 값이다. */
    public static final int MAX_PAYMENT_ID_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "entitlement_id")
    private UUID id;

    /** 권한을 산 사람. 이 사람의 포스트잇 저장에만 쓸 수 있다. */
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users user;

    /**
     * 인앱 결제 식별자. 같은 값으로 두 번 적립하지 않는다.
     *
     * <p>결제 자체를 검증하지는 않는다({@code OwnerOnlyEntitlementFacade#purchase} 참고).
     * 여기서는 멱등 키로만 쓴다.
     */
    @Column(name = "payment_id", length = MAX_PAYMENT_ID_LENGTH, nullable = false)
    private String paymentId;

    /** 이 권한을 쓴 시각. 아직 안 썼으면 비어 있다. */
    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    /** 결제로 적립되는 1회분 권한. */
    public static OwnerOnlyEntitlement purchased(final Users user, final String paymentId) {
        return OwnerOnlyEntitlement.builder().user(user).paymentId(paymentId).build();
    }

    public boolean isConsumed() {
        return Objects.nonNull(consumedAt);
    }

    public boolean isOwnedBy(final UUID userId) {
        return Objects.nonNull(user) && Objects.nonNull(userId) && userId.equals(user.getId());
    }

    /**
     * 이 권한을 쓴다.
     *
     * <p>이미 쓴 권한은 다시 쓰지 않는다. 차감 대상은 「미사용 행 중 가장 오래된 하나」를 잠그고 가져오지만,
     * 잠금을 놓쳐 같은 행이 두 번 오는 경우까지 여기서 막는다. 값을 덮어쓰면 결제 한 건으로 두 번 저장된다.
     *
     * @return 이번 호출로 소비되었으면 true, 이미 소비된 권한이면 false
     */
    public boolean consume(final LocalDateTime now) {
        if (isConsumed()) {
            return false;
        }
        this.consumedAt = now;
        return true;
    }
}
