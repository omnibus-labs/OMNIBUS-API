package umonaz.omnibus.postit.facade;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.exception.RewardTransactionNotFoundException;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.postit.domain.model.entity.OwnerOnlyEntitlement;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyEligibility;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyPurchase;
import umonaz.omnibus.postit.exception.PostItPaymentAlreadyUsedException;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementChecker;
import umonaz.omnibus.postit.repository.OwnerOnlyEntitlementRepository;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class OwnerOnlyEntitlementFacade {

    private final OwnerOnlyEntitlementRepository ownerOnlyEntitlementRepository;
    private final OwnerOnlyEntitlementChecker ownerOnlyEntitlementChecker;
    private final RelationLoader relationLoader;
    private final UserRepository userRepository;
    private final RewardedAdVerificationGuard rewardedAdVerificationGuard;

    @Transactional
    public OwnerOnlyPurchase purchase(final UUID userId, final String paymentId) {
        if (StringUtils.hasText(paymentId)) {
            final Optional<OwnerOnlyEntitlement> alreadyPaid =
                    ownerOnlyEntitlementRepository.findByPaymentId(paymentId);
            if (alreadyPaid.isPresent()) {
                if (!alreadyPaid.get().isOwnedBy(userId)) {
                    throw new PostItPaymentAlreadyUsedException();
                }
                return OwnerOnlyPurchase.alreadyGranted(ownerOnlyEntitlementChecker.countRemainingCredits(userId));
            }
        }

        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException();
        }

        final RewardedAdVerification reward = rewardedAdVerificationGuard.validateAndConsume(
                userId, RewardPurchaseType.POSTIT_OWNER_ONLY, null, LocalDateTime.now());

        ownerOnlyEntitlementRepository.save(OwnerOnlyEntitlement.purchased(
                userRepository.getReferenceById(userId), purchaseKey(reward, paymentId)));

        return OwnerOnlyPurchase.granted(ownerOnlyEntitlementChecker.countRemainingCredits(userId));
    }

    private String purchaseKey(final RewardedAdVerification reward, final String paymentId) {
        if (StringUtils.hasText(paymentId)) {
            return paymentId;
        }
        if (Objects.isNull(reward)) {
            throw new RewardTransactionNotFoundException();
        }
        return reward.getTransactionId();
    }

    @Transactional(readOnly = true)
    public OwnerOnlyEligibility checkEligibility(final UUID userId, final UUID targetUserId) {
        final Users user = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);

        final int remainingCredits = ownerOnlyEntitlementChecker.countRemainingCredits(userId);
        final boolean entitled =
                remainingCredits > 0 || ownerOnlyEntitlementChecker.hasOwnerOnlyVisibilityEntitlement(user);

        return OwnerOnlyEligibility.of(
                relationLoader.existsAcceptedBetween(userId, targetUserId), entitled, remainingCredits);
    }
}
