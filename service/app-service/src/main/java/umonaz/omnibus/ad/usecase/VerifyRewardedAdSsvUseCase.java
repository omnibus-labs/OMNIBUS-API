package umonaz.omnibus.ad.usecase;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.ad.domain.command.RewardedAdCustomData;
import umonaz.omnibus.ad.domain.command.RewardedAdSsvCallback;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.port.in.VerifyRewardedAdSsvService;
import umonaz.omnibus.ad.port.out.RewardedAdVerificationLoader;
import umonaz.omnibus.ad.port.out.RewardedAdVerificationSaver;
import umonaz.omnibus.client.admob.AdMobSsvProperties;
import umonaz.omnibus.client.admob.AdMobSsvSignatureVerifier;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;

@UseCase
@RequiredArgsConstructor
@Slf4j
public class VerifyRewardedAdSsvUseCase implements VerifyRewardedAdSsvService {

    private final AdMobSsvSignatureVerifier adMobSsvSignatureVerifier;
    private final RewardedAdVerificationLoader rewardedAdVerificationLoader;
    private final RewardedAdVerificationSaver rewardedAdVerificationSaver;
    private final UserRepository userRepository;
    private final AdMobSsvProperties adMobSsvProperties;

    @Override
    @Transactional
    public Optional<RewardedAdVerification> verifyAndRecord(final RewardedAdSsvCallback callback) {
        if (!adMobSsvSignatureVerifier.verify(callback.rawQueryString(), callback.signature(), callback.keyId())) {
            log.warn("[AdMobSsv] 서명 검증을 통과하지 못한 콜백을 버립니다. transactionId={}", callback.transactionId());
            return Optional.empty();
        }

        if (!adMobSsvProperties.allowsAdUnit(callback.adUnitId())) {
            log.warn(
                    "[AdMobSsv] 허용하지 않은 ad unit 의 콜백을 버립니다. adUnit={}, transactionId={}",
                    callback.adUnitId(),
                    callback.transactionId());
            return Optional.empty();
        }

        final Optional<RewardedAdVerification> already =
                rewardedAdVerificationLoader.loadByTransactionId(callback.transactionId());
        if (already.isPresent()) {
            return already;
        }

        final RewardedAdCustomData customData = callback.parsedCustomData();

        return Optional.of(rewardedAdVerificationSaver.execute(RewardedAdVerification.builder()
                .transactionId(callback.transactionId())
                .adUnitId(callback.adUnitId())
                .rewardAmount(callback.rewardAmount())
                .rewardItem(callback.rewardItem())
                .ssvTimestamp(callback.timestamp())
                .loginUser(resolveUser(callback.userId(), callback.transactionId()))
                .customData(callback.truncatedCustomData())
                .purchaseType(customData.purchaseType())
                .doorAdId(customData.doorAdId())
                .targetUserId(customData.targetUserId())
                .deleteSource(customData.deleteSource())
                .signatureVerified(Boolean.TRUE)
                .build()));
    }

    private Users resolveUser(final String userId, final String transactionId) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            log.warn("[AdMobSsv] user_id 가 없는 콜백입니다. transactionId={}", transactionId);
            return null;
        }

        final UUID parsed;
        try {
            parsed = UUID.fromString(userId.trim());
        } catch (final IllegalArgumentException e) {
            log.warn("[AdMobSsv] user_id 가 UUID 형식이 아닙니다. transactionId={}", transactionId);
            return null;
        }

        return userRepository.findById(parsed).orElseGet(() -> {
            log.warn("[AdMobSsv] user_id 에 해당하는 사용자가 없습니다. transactionId={}", transactionId);
            return null;
        });
    }
}
