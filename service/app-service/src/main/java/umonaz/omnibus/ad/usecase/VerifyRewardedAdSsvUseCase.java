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

/**
 * Google 이 보낸 AdMob SSV 콜백을 검증해 기록한다.
 *
 * <p>이 흐름의 요점은 <b>서명을 먼저 보고, 통과한 것만 저장한다</b>는 것이다. 이 엔드포인트는 Google 서버가
 * 부르는 자리라 JWT 가 없고, 그래서 누구나 두드릴 수 있다. 저장을 먼저 하거나 실패한 것까지 남기면 아무나
 * 이 표를 무한히 불릴 수 있다. 서명이 곧 인증이다.
 *
 * <p>서명 다음에 <b>ad unit 이 우리 것인지</b> 본다. 서명은 Google 이 보냈다는 것만 증명하므로, 다른 AdMob 앱이 SSV URL 에
 * 우리 주소를 넣으면 서명까지 맞는 콜백이 온다. 허용 목록은 {@link AdMobSsvProperties#allowsAdUnit} 이 가진다.
 *
 * <p>같은 {@code transaction_id} 가 다시 오면 저장하지 않고 있던 기록을 그대로 돌려준다. Google 은 응답을
 * 받지 못하면 같은 콜백을 다시 보내므로, 한 번의 리워드가 두 개의 기록이 되지 않게 한다.
 *
 * <p>{@code custom_data} 에서 뽑은 기능 구분과 대상을 <b>콜백을 받는 이 시점에</b> 칼럼으로 옮겨 둔다. 원문도
 * 함께 남기지만 그것만으로는 소비 조회가 JSON 을 뒤져야 하고, 그 조회는 비관적 잠금으로 도는 자리다. 앱이
 * 무엇을 사려고 광고를 띄웠는지는 콜백이 도착한 순간 확정되어 나중에 달라지지 않는다.
 */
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
            // 위조이거나, Google 이 서명한 뒤 누군가 값을 고친 콜백이다. 기록을 남기지 않는다.
            // 응답은 200 으로 둔다 — Google 은 200 이 아니면 같은 콜백을 다시 보내고, AdMob 콘솔의 URL 확인도 막힌다.
            log.warn("[AdMobSsv] 서명 검증을 통과하지 못한 콜백을 버립니다. transactionId={}", callback.transactionId());
            return Optional.empty();
        }

        if (!adMobSsvProperties.allowsAdUnit(callback.adUnitId())) {
            // 서명은 맞지만 우리 앱의 ad unit 이 아니다. 다른 AdMob 앱이 SSV URL 에 우리 주소를 넣은 콜백이다.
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

    /**
     * SSV 의 {@code user_id} 를 우리 사용자로 잇는다. 이을 수 없으면 비워 둔다.
     *
     * <p>Google 은 앱이 넣어 준 문자열을 그대로 돌려주므로 UUID 가 아닌 값이나 탈퇴한 사용자가 올 수 있다.
     * 그때 콜백을 거절하면 Google 이 영영 재시도하고 기록도 남지 않는다. 사용자를 비운 채 행만 남기면
     * 그 리워드는 삭제 시점의 본인 확인(AD-007)에서 걸려 쓸 수 없다 — 안전한 쪽으로 자연히 떨어진다.
     *
     * <p>사용자를 찾지 못한 사실은 로그로 남긴다. 앱이 SSV 옵션을 빠뜨렸는지, 값 형식이 어긋났는지는
     * 이 로그가 없으면 콜백이 조용히 쌓이는 동안 아무도 알 수 없다.
     */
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
