package umonaz.omnibus.knock.facade;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.event.PushCategory;
import umonaz.omnibus.event.PushRequestedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.knock.exception.KnockNotFoundException;
import umonaz.omnibus.knock.exception.PaymentAlreadyUsedException;
import umonaz.omnibus.knock.exception.SelfKnockException;
import umonaz.omnibus.knock.projection.KnockEligibility;
import umonaz.omnibus.knock.projection.KnockNotification;
import umonaz.omnibus.knock.projection.KnockResult;
import umonaz.omnibus.knock.projection.VisitAccess;
import umonaz.omnibus.knock.rdb.entity.Knock;
import umonaz.omnibus.knock.repository.KnockRepository;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class KnockFacade {

    // repository
    private final KnockRepository knockRepository;
    private final UserRepository userRepository;
    private final EventPublisher eventPublisher;
    private final RewardedAdVerificationGuard rewardedAdVerificationGuard;

    @Transactional(readOnly = true)
    public KnockEligibility checkEligibility(final UUID knockerUserId, final UUID targetUserId) {
        rejectSelfKnock(knockerUserId, targetUserId);
        return KnockEligibility.of(freeKnockAvailable(knockerUserId, targetUserId, today()));
    }

    @Transactional
    public KnockResult knock(final UUID knockerUserId, final UUID targetUserId, final String paymentId) {
        rejectSelfKnock(knockerUserId, targetUserId);
        if (!userRepository.existsById(targetUserId)) {
            throw new UserNotFoundException();
        }

        final ZonedDateTime now = now();
        if (Objects.nonNull(paymentId)) {
            return KnockResult.of(paidKnock(knockerUserId, targetUserId, paymentId, now));
        }

        if (!freeKnockAvailable(knockerUserId, targetUserId, now.toLocalDate())) {
            return KnockResult.paymentRequired();
        }

        final Knock saved = knockRepository.save(Knock.free(
                userRepository.getReferenceById(knockerUserId), userRepository.getReferenceById(targetUserId), now));
        notifyKnockReceived(knockerUserId, targetUserId, saved.getId());
        return KnockResult.of(saved);
    }

    @Transactional(readOnly = true)
    public List<KnockNotification> findReceivedKnocks(final UUID doorOwnerUserId) {
        return knockRepository.findReceivedKnocks(doorOwnerUserId, now().toLocalDateTime()).stream()
                .map(KnockNotification::received)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<KnockNotification> findVisitGrants(final UUID knockerUserId) {
        return knockRepository.findVisitGrants(knockerUserId, now().toLocalDateTime()).stream()
                .map(KnockNotification::visitGranted)
                .toList();
    }

    @Transactional
    public KnockNotification grant(final UUID doorOwnerUserId, final UUID knockId) {
        final Knock knock = knockRepository.findWithUsersById(knockId).orElseThrow(KnockNotFoundException::new);
        knock.grantBy(doorOwnerUserId, now());
        eventPublisher.publish(new PushRequestedEvent(
                PushCategory.KNOCK_VISIT_GRANTED, knock.getKnocker().getId(), doorOwnerUserId, knockId, knockId));
        return KnockNotification.grantIssued(knock);
    }

    @Transactional
    public void deleteNotification(final UUID loginUserId, final UUID knockId) {
        knockRepository
                .findById(knockId)
                .orElseThrow(KnockNotFoundException::new)
                .deleteBy(loginUserId, now());
    }

    @Transactional(readOnly = true)
    public VisitAccess checkVisitAccess(final UUID visitorUserId, final UUID doorOwnerUserId) {
        final ZonedDateTime now = now();
        return VisitAccess.of(
                knockRepository
                        .findLatestVisitExpiresAt(visitorUserId, doorOwnerUserId, now.toLocalDateTime())
                        .orElse(null),
                now);
    }

    private Knock paidKnock(
            final UUID knockerUserId, final UUID targetUserId, final String paymentId, final ZonedDateTime now) {
        final Optional<Knock> alreadyPaid = knockRepository.findByPaymentId(paymentId);
        if (alreadyPaid.isPresent()) {
            final Knock knock = alreadyPaid.get();
            if (!knock.isKnocker(knockerUserId) || !knock.isDoorOwner(targetUserId)) {
                throw new PaymentAlreadyUsedException();
            }
            return knock;
        }

        rewardedAdVerificationGuard.validateAndConsume(
                knockerUserId, RewardPurchaseType.KNOCK, targetUserId, now.toLocalDateTime());

        final Knock saved = knockRepository.save(Knock.paid(
                userRepository.getReferenceById(knockerUserId),
                userRepository.getReferenceById(targetUserId),
                paymentId,
                now));
        notifyKnockReceived(knockerUserId, targetUserId, saved.getId());
        return saved;
    }

    private void notifyKnockReceived(final UUID knockerUserId, final UUID doorOwnerUserId, final UUID knockId) {
        eventPublisher.publish(
                new PushRequestedEvent(PushCategory.KNOCK_RECEIVED, doorOwnerUserId, knockerUserId, knockId, knockId));
    }

    private boolean freeKnockAvailable(final UUID knockerUserId, final UUID targetUserId, final LocalDate today) {
        return !knockRepository.existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(knockerUserId, targetUserId, today);
    }

    private void rejectSelfKnock(final UUID knockerUserId, final UUID targetUserId) {
        if (knockerUserId.equals(targetUserId)) {
            throw new SelfKnockException();
        }
    }

    private ZonedDateTime now() {
        return ZonedDateTime.now(Knock.KNOCK_ZONE);
    }

    private LocalDate today() {
        return LocalDate.now(Knock.KNOCK_ZONE);
    }
}
