package umonaz.omnibus.ad.ssv;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import umonaz.omnibus.ad.adapter.DoorAdJpaLoader;
import umonaz.omnibus.ad.adapter.DoorAdJpaSaver;
import umonaz.omnibus.ad.adapter.RewardedAdVerificationJpaLoader;
import umonaz.omnibus.ad.adapter.RewardedAdVerificationJpaSaver;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;
import umonaz.omnibus.ad.domain.command.RewardedAdSsvCallback;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.constant.DoorAdStatus;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;
import umonaz.omnibus.ad.exception.RewardTransactionAdMismatchException;
import umonaz.omnibus.ad.exception.RewardTransactionAlreadyUsedException;
import umonaz.omnibus.ad.exception.RewardTransactionNotFoundException;
import umonaz.omnibus.ad.exception.RewardTransactionNotOwnedException;
import umonaz.omnibus.ad.facade.RewardedAdSsvFacade;
import umonaz.omnibus.ad.repository.AdImageRepository;
import umonaz.omnibus.ad.repository.DoorAdRepository;
import umonaz.omnibus.ad.repository.RewardedAdVerificationRepository;
import umonaz.omnibus.ad.usecase.DeleteDoorAdUseCase;
import umonaz.omnibus.ad.usecase.VerifyRewardedAdSsvUseCase;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.asset.repository.AssetRepository;
import umonaz.omnibus.client.admob.AdMobSsvProperties;
import umonaz.omnibus.client.admob.AdMobSsvSignatureVerifier;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.users.adapter.UserJpaLoader;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;

/**
 * SSV 콜백 수신부터 전단지 삭제까지를 실제 DB 로 확인한다.
 *
 * <p>요청서의 완료 기준 1~7 을 그대로 따라간다 — 콜백을 기록하고, 그 기록 하나로 전단지 하나를 지우고,
 * 같은 기록으로는 두 번 지울 수 없고, 남의 기록이나 다른 전단지로는 지울 수 없다는 것.
 * 단위 테스트는 각 조각을 목으로 세워 보므로 이 네 가지가 <b>한 줄로 이어지는지</b>는 보지 못한다.
 *
 * <p>서명 검증만 목으로 세운다. 그 규칙 자체는 {@code AdMobSsvSignatureVerifierTest} 가 실제 ECDSA 키로
 * 확인하고, 여기서 확인하려는 것은 「검증을 통과한 뒤 무엇이 저장되고 무엇이 소비되는가」이기 때문이다.
 *
 * <p>테스트 자신은 트랜잭션을 열지 않는다({@code NOT_SUPPORTED}). @DataJpaTest 기본값처럼 바깥 트랜잭션을
 * 쥐고 있으면, 실패를 확인하는 단계에서 유즈케이스가 던진 예외가 그 트랜잭션을 rollback-only 로 표시해
 * 뒤따르는 단계가 통째로 실패한다. 실제 서비스에서도 요청 세 번은 트랜잭션 세 개다.
 */
@DataJpaTest(properties = {"spring.flyway.enabled=false", "omnibus.ad.ssv.required=true"})
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@EnableConfigurationProperties(AdMobSsvProperties.class)
@Import({
    VerifyRewardedAdSsvUseCase.class,
    RewardedAdSsvFacade.class,
    DeleteDoorAdUseCase.class,
    RewardedAdVerificationGuard.class,
    RewardedAdVerificationJpaLoader.class,
    RewardedAdVerificationJpaSaver.class,
    DoorAdJpaLoader.class,
    DoorAdJpaSaver.class,
    UserJpaLoader.class
})
@DisplayName("보상형 광고 SSV — 콜백 수신부터 전단지 삭제까지")
class RewardedAdSsvIntegrationTest {

    private static final String TRANSACTION_ID = "ssv-transaction-1";

    @Autowired
    private RewardedAdSsvFacade rewardedAdSsvFacade;

    @Autowired
    private DeleteDoorAdUseCase deleteDoorAdUseCase;

    @Autowired
    private RewardedAdVerificationGuard rewardedAdVerificationGuard;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private RewardedAdVerificationRepository rewardedAdVerificationRepository;

    @Autowired
    private DoorAdRepository doorAdRepository;

    @Autowired
    private AdImageRepository adImageRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private UserRepository userRepository;

    /** 서명 규칙 자체는 AdMobSsvSignatureVerifierTest 가 실제 키로 본다. */
    @MockitoBean
    private AdMobSsvSignatureVerifier adMobSsvSignatureVerifier;

    /** 「전단지 사라짐」 이벤트를 받는 쪽이 아직 없다. */
    @MockitoBean
    private EventPublisher eventPublisher;

    private Users viewer;
    private Users doorOwner;
    private DoorAd doorAd;

    @BeforeEach
    void setUp() {
        rewardedAdVerificationRepository.deleteAll();
        doorAdRepository.deleteAll();

        given(adMobSsvSignatureVerifier.verify(anyString(), anyString(), anyString()))
                .willReturn(true);

        viewer = userRepository.save(newUser("시청자"));

        Door door = Door.builder().build();
        doorOwner = userRepository.save(newUser("문주인").toBuilder().door(door).build());

        // asset 은 파일명·URI 가 모두 유니크다. 테스트마다 새로 만들므로 값도 매번 다르게 준다.
        String assetKey = UUID.randomUUID().toString();
        Asset asset = assetRepository.save(Asset.builder()
                .fileName("flyer_" + assetKey + ".png")
                .encryptFileName("encrypted-flyer-" + assetKey)
                .fullURI("http://localhost/api/asset/" + assetKey)
                .assetType(AssetType.STATIC_FLYER)
                .build());
        AdImage adImage = adImageRepository.save(AdImage.builder().image(asset).build());

        doorAd = doorAdRepository.save(DoorAd.builder()
                .door(doorOwner.getDoor())
                .doorOwner(doorOwner)
                .adImage(adImage)
                .position(AdPosition.of(0.3, 0.4))
                .attachedAt(LocalDateTime.now().minusHours(12))
                .build());
    }

    private Users newUser(final String name) {
        return Users.builder()
                .name(name)
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .userCode(UUID.randomUUID().toString().substring(0, 8))
                .build();
    }

    private RewardedAdSsvCallback callback(final String transactionId, final UUID userId, final UUID targetDoorAdId) {
        String customData = "{\"doorAdId\":\"" + targetDoorAdId + "\",\"deleteSource\":\"FEED\"}";
        return new RewardedAdSsvCallback(
                "ca-app-pub-1/2",
                1,
                "flyer",
                1_757_000_000_000L,
                transactionId,
                userId.toString(),
                customData,
                "transaction_id=" + transactionId + "&signature=sig&key_id=1",
                "sig",
                "1");
    }

    /** 전단지 밖의 기능이 쓰는 콜백. 대상이 없는 기능은 {@code targetUserId} 를 넘기지 않는다. */
    private RewardedAdSsvCallback callback(
            final String transactionId,
            final UUID userId,
            final RewardPurchaseType purchaseType,
            final UUID targetUserId) {
        String customData = Objects.isNull(targetUserId)
                ? "{\"purchaseType\":\"" + purchaseType + "\"}"
                : "{\"purchaseType\":\"" + purchaseType + "\",\"targetUserId\":\"" + targetUserId + "\"}";
        return new RewardedAdSsvCallback(
                "ca-app-pub-1/2",
                1,
                "reward",
                1_757_000_000_000L,
                transactionId,
                userId.toString(),
                customData,
                "transaction_id=" + transactionId + "&signature=sig&key_id=1",
                "sig",
                "1");
    }

    private DoorAdDeleteCommand deleteCommand(final String rewardTransactionId) {
        return new DoorAdDeleteCommand(DeleteSource.FEED, rewardTransactionId, null);
    }

    @Test
    @DisplayName("콜백 기록 -> 삭제 성공 -> 같은 기록으로는 다시 지울 수 없다")
    void callbackThenDeleteThenReuseIsRejected() {
        rewardedAdSsvFacade.recordVerification(callback(TRANSACTION_ID, viewer.getId(), doorAd.getId()));

        RewardedAdVerification recorded = rewardedAdVerificationRepository
                .findByTransactionId(TRANSACTION_ID)
                .orElseThrow();
        assertThat(recorded.isSignatureVerified()).isTrue();
        assertThat(recorded.getDoorAdId()).isEqualTo(doorAd.getId());
        assertThat(recorded.isConsumed()).isFalse();

        DoorAd deleted = deleteDoorAdUseCase.delete(doorAd.getId(), viewer.getId(), deleteCommand(TRANSACTION_ID));

        assertThat(deleted.getStatus()).isEqualTo(DoorAdStatus.DELETED);
        assertThat(doorAdRepository.findActiveByDoorId(doorOwner.getDoor().getId()))
                .isEmpty();

        RewardedAdVerification consumed = rewardedAdVerificationRepository
                .findByTransactionId(TRANSACTION_ID)
                .orElseThrow();
        assertThat(consumed.isConsumed()).isTrue();
        assertThat(consumed.getConsumedDoorAdId()).isEqualTo(doorAd.getId());

        UUID doorAdId = doorAd.getId();
        UUID viewerId = viewer.getId();
        assertThatThrownBy(() -> deleteDoorAdUseCase.delete(doorAdId, viewerId, deleteCommand(TRANSACTION_ID)))
                .isInstanceOf(RewardTransactionAlreadyUsedException.class);
    }

    @Test
    @DisplayName("앱 정상 흐름 — transaction_id 없이 지우면 서버가 사용자·전단지로 리워드를 찾아 쓴다")
    void deleteWithoutTransactionIdConsumesFoundReward() {
        rewardedAdSsvFacade.recordVerification(callback(TRANSACTION_ID, viewer.getId(), doorAd.getId()));

        DoorAd deleted = deleteDoorAdUseCase.delete(doorAd.getId(), viewer.getId(), deleteCommand(null));

        assertThat(deleted.getStatus()).isEqualTo(DoorAdStatus.DELETED);

        RewardedAdVerification consumed = rewardedAdVerificationRepository
                .findByTransactionId(TRANSACTION_ID)
                .orElseThrow();
        assertThat(consumed.isConsumed()).isTrue();
        assertThat(consumed.getConsumedDoorAdId()).isEqualTo(doorAd.getId());
    }

    @Test
    @DisplayName("리워드 없이 지우려 하면 AD-006 이고 전단지는 그대로다")
    void deleteWithoutRewardIsRejected() {
        UUID doorAdId = doorAd.getId();
        UUID viewerId = viewer.getId();

        assertThatThrownBy(() -> deleteDoorAdUseCase.delete(doorAdId, viewerId, deleteCommand(null)))
                .isInstanceOf(RewardTransactionNotFoundException.class);

        assertThat(doorAdRepository.findById(doorAdId).orElseThrow().getStatus())
                .isEqualTo(DoorAdStatus.ACTIVE);
    }

    @Test
    @DisplayName("남의 리워드밖에 없으면 transaction_id 없이도 못 지운다 — 찾는 단계에서 걸러진다")
    void otherUsersRewardIsNotFoundByDoorAd() {
        rewardedAdSsvFacade.recordVerification(callback(TRANSACTION_ID, viewer.getId(), doorAd.getId()));

        UUID doorAdId = doorAd.getId();
        UUID strangerId = doorOwner.getId();

        assertThatThrownBy(() -> deleteDoorAdUseCase.delete(doorAdId, strangerId, deleteCommand(null)))
                .isInstanceOf(RewardTransactionNotFoundException.class);

        assertThat(doorAdRepository.findById(doorAdId).orElseThrow().getStatus())
                .isEqualTo(DoorAdStatus.ACTIVE);
    }

    @Test
    @DisplayName("이미 쓴 리워드뿐이면 transaction_id 없이 다시 지울 수 없다")
    void consumedRewardIsNotFoundAgain() {
        rewardedAdSsvFacade.recordVerification(callback(TRANSACTION_ID, viewer.getId(), doorAd.getId()));
        deleteDoorAdUseCase.delete(doorAd.getId(), viewer.getId(), deleteCommand(null));

        UUID doorAdId = doorAd.getId();
        UUID viewerId = viewer.getId();

        assertThatThrownBy(() -> deleteDoorAdUseCase.delete(doorAdId, viewerId, deleteCommand(null)))
                .isInstanceOf(RewardTransactionNotFoundException.class);
    }

    @Test
    @DisplayName("콜백이 아직 도착하지 않았으면 AD-006 이다 — 앱이 잠시 뒤 다시 보낸다")
    void deleteBeforeCallbackArrivesIsNotFound() {
        UUID doorAdId = doorAd.getId();
        UUID viewerId = viewer.getId();

        assertThatThrownBy(() -> deleteDoorAdUseCase.delete(doorAdId, viewerId, deleteCommand("not-arrived-yet")))
                .isInstanceOf(RewardTransactionNotFoundException.class);
    }

    @Test
    @DisplayName("남의 리워드로는 지울 수 없다")
    void otherUsersRewardIsRejected() {
        rewardedAdSsvFacade.recordVerification(callback(TRANSACTION_ID, viewer.getId(), doorAd.getId()));

        UUID doorAdId = doorAd.getId();
        UUID strangerId = doorOwner.getId();

        assertThatThrownBy(() -> deleteDoorAdUseCase.delete(doorAdId, strangerId, deleteCommand(TRANSACTION_ID)))
                .isInstanceOf(RewardTransactionNotOwnedException.class);

        assertThat(doorAdRepository.findById(doorAdId).orElseThrow().getStatus())
                .isEqualTo(DoorAdStatus.ACTIVE);
    }

    @Test
    @DisplayName("다른 전단지를 위한 리워드로는 지울 수 없다")
    void otherDoorAdRewardIsRejected() {
        rewardedAdSsvFacade.recordVerification(callback(TRANSACTION_ID, viewer.getId(), UUID.randomUUID()));

        UUID doorAdId = doorAd.getId();
        UUID viewerId = viewer.getId();

        assertThatThrownBy(() -> deleteDoorAdUseCase.delete(doorAdId, viewerId, deleteCommand(TRANSACTION_ID)))
                .isInstanceOf(RewardTransactionAdMismatchException.class);
    }

    @Test
    @DisplayName("서명이 틀린 콜백은 기록되지 않는다 — 그 transaction_id 로는 지울 수도 없다")
    void invalidSignatureLeavesNoRecord() {
        given(adMobSsvSignatureVerifier.verify(anyString(), anyString(), anyString()))
                .willReturn(false);

        assertThat(rewardedAdSsvFacade.recordVerification(callback(TRANSACTION_ID, viewer.getId(), doorAd.getId())))
                .isEmpty();

        assertThat(rewardedAdVerificationRepository.findByTransactionId(TRANSACTION_ID))
                .isEmpty();

        UUID doorAdId = doorAd.getId();
        UUID viewerId = viewer.getId();
        assertThatThrownBy(() -> deleteDoorAdUseCase.delete(doorAdId, viewerId, deleteCommand(TRANSACTION_ID)))
                .isInstanceOf(RewardTransactionNotFoundException.class);
    }

    @Test
    @DisplayName("같은 콜백이 두 번 와도 기록은 하나다 — Google 은 응답을 못 받으면 다시 보낸다")
    void duplicateCallbackKeepsSingleRecord() {
        RewardedAdVerification first = rewardedAdSsvFacade
                .recordVerification(callback(TRANSACTION_ID, viewer.getId(), doorAd.getId()))
                .orElseThrow();
        RewardedAdVerification second = rewardedAdSsvFacade
                .recordVerification(callback(TRANSACTION_ID, viewer.getId(), doorAd.getId()))
                .orElseThrow();

        assertThat(second.getId()).isEqualTo(first.getId());
        assertThat(rewardedAdVerificationRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("삭제가 실패하면 리워드도 소비되지 않는다 — 같은 요청을 다시 시도할 수 있다")
    void failedDeleteDoesNotConsumeReward() {
        rewardedAdSsvFacade.recordVerification(callback(TRANSACTION_ID, viewer.getId(), doorAd.getId()));

        // 문 주인이 먼저 지워 버린 상황. 두 번째 삭제는 AD-002 로 떨어진다.
        DoorAd stored = doorAdRepository.findById(doorAd.getId()).orElseThrow();
        stored.delete(doorOwner, DeleteSource.MY_DOOR, LocalDateTime.now());
        doorAdRepository.save(stored);

        UUID doorAdId = doorAd.getId();
        UUID viewerId = viewer.getId();
        assertThatThrownBy(() -> deleteDoorAdUseCase.delete(doorAdId, viewerId, deleteCommand(TRANSACTION_ID)))
                .isInstanceOf(umonaz.omnibus.ad.exception.DoorAdAlreadyDeletedException.class);

        assertThat(rewardedAdVerificationRepository
                        .findByTransactionId(TRANSACTION_ID)
                        .orElseThrow()
                        .isConsumed())
                .isFalse();
    }

    /**
     * 전단지 밖의 다섯 기능이 쓰는 조회 경로.
     *
     * <p>소비 조회는 기능이 쓰는 칸에만 조건을 걸고 나머지는 {@code :파라미터 is null} 로 걷어 낸다. 전단지 삭제
     * 시나리오는 {@code doorAdId} 쪽만 지나가므로, 대상이 상대 사용자인 경우와 대상이 아예 없는 경우를 실제 DB 로
     * 한 번씩 밟는다.
     */
    @Nested
    @DisplayName("기능별 리워드 조회 — 대상이 있는 기능과 없는 기능")
    class ClaimLookup {

        /**
         * 소비 조회는 비관적 잠금으로 돌아 트랜잭션 안에서만 의미가 있다. 실제 서비스에서는 기능 API 의
         * {@code @Transactional} 이 그 자리를 맡으므로, 여기서는 그 경계를 흉내 낸다.
         */
        private <T> T inTransaction(final java.util.function.Supplier<T> work) {
            return new TransactionTemplate(transactionManager).execute(status -> work.get());
        }

        @Test
        @DisplayName("상대에 묶인 리워드를 그 상대로 찾아 소비한다")
        void 대상이_있는_기능() {
            rewardedAdSsvFacade.recordVerification(
                    callback("ssv-knock-1", viewer.getId(), RewardPurchaseType.KNOCK, doorOwner.getId()));

            RewardedAdVerification consumed = inTransaction(() -> rewardedAdVerificationGuard.validateAndConsume(
                    viewer.getId(), RewardPurchaseType.KNOCK, doorOwner.getId(), LocalDateTime.now()));

            assertThat(consumed).isNotNull();
            assertThat(consumed.getTransactionId()).isEqualTo("ssv-knock-1");
            assertThat(rewardedAdVerificationRepository
                            .findByTransactionId("ssv-knock-1")
                            .orElseThrow()
                            .isConsumed())
                    .isTrue();
        }

        @Test
        @DisplayName("다른 상대의 리워드는 찾지 못한다 — A 의 문 앞에서 본 광고로 B 에게 쓸 수 없다")
        void 다른_상대의_리워드는_못_찾는다() {
            rewardedAdSsvFacade.recordVerification(
                    callback("ssv-knock-2", viewer.getId(), RewardPurchaseType.KNOCK, doorOwner.getId()));

            UUID otherTarget = UUID.randomUUID();
            LocalDateTime now = LocalDateTime.now();

            assertThatThrownBy(() -> inTransaction(() -> rewardedAdVerificationGuard.validateAndConsume(
                            viewer.getId(), RewardPurchaseType.KNOCK, otherTarget, now)))
                    .isInstanceOf(RewardTransactionNotFoundException.class);
        }

        @Test
        @DisplayName("다른 기능의 리워드는 찾지 못한다 — 전단지 광고로 노크를 보낼 수 없다")
        void 다른_기능의_리워드는_못_찾는다() {
            rewardedAdSsvFacade.recordVerification(callback(TRANSACTION_ID, viewer.getId(), doorAd.getId()));

            UUID targetUserId = doorOwner.getId();
            LocalDateTime now = LocalDateTime.now();

            assertThatThrownBy(() -> inTransaction(() -> rewardedAdVerificationGuard.validateAndConsume(
                            viewer.getId(), RewardPurchaseType.KNOCK, targetUserId, now)))
                    .isInstanceOf(RewardTransactionNotFoundException.class);
        }

        @Test
        @DisplayName("대상이 없는 기능은 대상을 비운 채 찾는다")
        void 대상이_없는_기능() {
            rewardedAdSsvFacade.recordVerification(
                    callback("ssv-eraser-1", viewer.getId(), RewardPurchaseType.PAID_ERASER, null));

            RewardedAdVerification consumed = inTransaction(() -> rewardedAdVerificationGuard.validateAndConsume(
                    viewer.getId(), RewardPurchaseType.PAID_ERASER, null, LocalDateTime.now()));

            assertThat(consumed).isNotNull();
            assertThat(consumed.getTransactionId()).isEqualTo("ssv-eraser-1");
        }

        @Test
        @DisplayName("같은 리워드를 두 번 쓸 수 없다 — 소비된 행은 다음 조회에 걸리지 않는다")
        void 두_번_쓸_수_없다() {
            rewardedAdSsvFacade.recordVerification(
                    callback("ssv-eraser-2", viewer.getId(), RewardPurchaseType.PAID_ERASER, null));
            inTransaction(() -> rewardedAdVerificationGuard.validateAndConsume(
                    viewer.getId(), RewardPurchaseType.PAID_ERASER, null, LocalDateTime.now()));

            UUID viewerId = viewer.getId();
            LocalDateTime now = LocalDateTime.now();

            assertThatThrownBy(() -> inTransaction(() -> rewardedAdVerificationGuard.validateAndConsume(
                            viewerId, RewardPurchaseType.PAID_ERASER, null, now)))
                    .isInstanceOf(RewardTransactionNotFoundException.class);
        }
    }
}
