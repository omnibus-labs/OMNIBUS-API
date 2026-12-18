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

    public static final int MAX_PAYMENT_ID_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "entitlement_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users user;

    @Column(name = "payment_id", length = MAX_PAYMENT_ID_LENGTH, nullable = false)
    private String paymentId;

    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    public static OwnerOnlyEntitlement purchased(final Users user, final String paymentId) {
        return OwnerOnlyEntitlement.builder().user(user).paymentId(paymentId).build();
    }

    public boolean isConsumed() {
        return Objects.nonNull(consumedAt);
    }

    public boolean isOwnedBy(final UUID userId) {
        return Objects.nonNull(user) && Objects.nonNull(userId) && userId.equals(user.getId());
    }

    public boolean consume(final LocalDateTime now) {
        if (isConsumed()) {
            return false;
        }
        this.consumedAt = now;
        return true;
    }
}
