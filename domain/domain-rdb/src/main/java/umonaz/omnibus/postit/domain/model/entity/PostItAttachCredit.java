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

    public static final ZoneId QUOTA_ZONE = KstTime.ZONE;

    public static final int MAX_PAYMENT_ID_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "credit_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "author_user_id", referencedColumnName = "id", nullable = false)
    private Users author;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "door_owner_user_id", referencedColumnName = "id", nullable = false)
    private Users doorOwner;

    @Column(name = "free_attached_on")
    private LocalDate freeAttachedOn;

    @Column(name = "payment_id", length = MAX_PAYMENT_ID_LENGTH)
    private String paymentId;

    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    public static PostItAttachCredit freeUsed(final Users author, final Users doorOwner, final ZonedDateTime now) {
        return PostItAttachCredit.builder()
                .author(author)
                .doorOwner(doorOwner)
                .freeAttachedOn(now.toLocalDate())
                .consumedAt(now.toLocalDateTime())
                .build();
    }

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

    public boolean isPurchaseOf(final UUID authorUserId, final UUID doorOwnerUserId) {
        return Objects.nonNull(author)
                && Objects.nonNull(doorOwner)
                && Objects.equals(author.getId(), authorUserId)
                && Objects.equals(doorOwner.getId(), doorOwnerUserId);
    }

    public boolean consume(final LocalDateTime now) {
        if (isConsumed()) {
            return false;
        }
        this.consumedAt = now;
        return true;
    }
}
