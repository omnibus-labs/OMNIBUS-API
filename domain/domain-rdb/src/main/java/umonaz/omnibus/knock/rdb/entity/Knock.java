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

    public static final ZoneId KNOCK_ZONE = KstTime.ZONE;

    public static final Duration RESPONSE_WINDOW = Duration.ofHours(24);

    public static final Duration VISIT_WINDOW = Duration.ofHours(24);

    public static final int MAX_PAYMENT_ID_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "knock_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "knocker_user_id", referencedColumnName = "id", nullable = false)
    private Users knocker;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "door_owner_user_id", referencedColumnName = "id", nullable = false)
    private Users doorOwner;

    @Column(name = "free_knocked_on")
    private LocalDate freeKnockedOn;

    @Column(name = "payment_id", length = MAX_PAYMENT_ID_LENGTH)
    private String paymentId;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "granted_at")
    private LocalDateTime grantedAt;

    @Column(name = "visit_expires_at")
    private LocalDateTime visitExpiresAt;

    @Column(name = "knocker_deleted_at")
    private LocalDateTime knockerDeletedAt;

    @Column(name = "owner_deleted_at")
    private LocalDateTime ownerDeletedAt;

    public static Knock free(final Users knocker, final Users doorOwner, final ZonedDateTime now) {
        return knock(knocker, doorOwner, now).freeKnockedOn(now.toLocalDate()).build();
    }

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
