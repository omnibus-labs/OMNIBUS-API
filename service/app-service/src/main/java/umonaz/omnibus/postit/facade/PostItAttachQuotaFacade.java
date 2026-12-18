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
import umonaz.omnibus.postit.domain.model.entity.PostItAttachCredit;
import umonaz.omnibus.postit.domain.projection.PostItAttachEligibility;
import umonaz.omnibus.postit.domain.projection.PostItAttachPurchase;
import umonaz.omnibus.postit.exception.AttachOwnDoorForBiddenException;
import umonaz.omnibus.postit.exception.PostItPaymentAlreadyUsedException;
import umonaz.omnibus.postit.quota.PostItAttachQuota;
import umonaz.omnibus.postit.repository.PostItAttachCreditRepository;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class PostItAttachQuotaFacade {

    private final PostItAttachQuota postItAttachQuota;
    private final PostItAttachCreditRepository postItAttachCreditRepository;
    private final UserRepository userRepository;
    private final RewardedAdVerificationGuard rewardedAdVerificationGuard;

    @Transactional(readOnly = true)
    public PostItAttachEligibility checkEligibility(final UUID userId, final UUID targetUserId) {
        verifyTarget(userId, targetUserId);
        return postItAttachQuota.evaluate(userId, targetUserId);
    }

    @Transactional
    public PostItAttachPurchase purchaseExtraAttach(
            final UUID userId, final UUID targetUserId, final String paymentId) {
        if (StringUtils.hasText(paymentId)) {
            final Optional<PostItAttachCredit> alreadyPaid = postItAttachCreditRepository.findByPaymentId(paymentId);
            if (alreadyPaid.isPresent()) {
                if (!alreadyPaid.get().isPurchaseOf(userId, targetUserId)) {
                    throw new PostItPaymentAlreadyUsedException();
                }
                return PostItAttachPurchase.alreadyGranted(postItAttachQuota.countPaidCredits(userId, targetUserId));
            }
        }

        verifyTarget(userId, targetUserId);

        final RewardedAdVerification reward = rewardedAdVerificationGuard.validateAndConsume(
                userId, RewardPurchaseType.POSTIT_ATTACH, targetUserId, LocalDateTime.now());

        postItAttachCreditRepository.save(PostItAttachCredit.purchased(
                userRepository.getReferenceById(userId),
                userRepository.getReferenceById(targetUserId),
                purchaseKey(reward, paymentId)));

        return PostItAttachPurchase.granted(postItAttachQuota.countPaidCredits(userId, targetUserId));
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

    private void verifyTarget(final UUID userId, final UUID targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new AttachOwnDoorForBiddenException();
        }
        if (!userRepository.existsById(targetUserId)) {
            throw new UserNotFoundException();
        }
    }
}
