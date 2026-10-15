package umonaz.omnibus.ad.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import umonaz.omnibus.ad.domain.command.RewardedAdSsvCallback;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.port.out.RewardedAdVerificationLoader;
import umonaz.omnibus.ad.port.out.RewardedAdVerificationSaver;
import umonaz.omnibus.client.admob.AdMobSsvProperties;
import umonaz.omnibus.client.admob.AdMobSsvSignatureVerifier;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;

@DisplayName("VerifyRewardedAdSsvUseCase — AdMob SSV 콜백 기록")
class VerifyRewardedAdSsvUseCaseTest {

    private static final String TRANSACTION_ID = "ssv-transaction-1";

    private AdMobSsvSignatureVerifier signatureVerifier;
    private RewardedAdVerificationLoader loader;
    private RewardedAdVerificationSaver saver;
    private UserRepository userRepository;
    private VerifyRewardedAdSsvUseCase useCase;

    private Users viewer;
    private UUID doorAdId;

    @BeforeEach
    void setUp() {
        signatureVerifier = mock(AdMobSsvSignatureVerifier.class);
        loader = mock(RewardedAdVerificationLoader.class);
        saver = mock(RewardedAdVerificationSaver.class);
        userRepository = mock(UserRepository.class);
        useCase = useCaseAllowing(List.of());

        viewer = Users.builder().id(UUID.randomUUID()).name("시청자").build();
        doorAdId = UUID.randomUUID();

        given(saver.execute(any())).willAnswer(invocation -> invocation.getArgument(0));
    }

    private VerifyRewardedAdSsvUseCase useCaseAllowing(final List<String> allowedAdUnits) {
        return new VerifyRewardedAdSsvUseCase(
                signatureVerifier,
                loader,
                saver,
                userRepository,
                new AdMobSsvProperties(null, null, null, null, null, allowedAdUnits));
    }

    private RewardedAdSsvCallback callback(final String userId, final String customData) {
        return new RewardedAdSsvCallback(
                "1234567890",
                1,
                "flyer",
                1_757_000_000_000L,
                TRANSACTION_ID,
                userId,
                customData,
                "ad_unit=1&transaction_id=" + TRANSACTION_ID + "&signature=sig&key_id=1",
                "sig",
                "1");
    }

    private String customData() {
        return "{\"doorAdId\":\"" + doorAdId + "\",\"deleteSource\":\"FEED\"}";
    }

    private void givenSignatureValid(final boolean valid) {
        given(signatureVerifier.verify(anyString(), anyString(), anyString())).willReturn(valid);
    }

    @Nested
    @DisplayName("서명 검증")
    class SignatureCheck {

        @Test
        @DisplayName("서명이 맞으면 기록한다")
        void validSignatureIsRecorded() {
            givenSignatureValid(true);
            given(loader.loadByTransactionId(TRANSACTION_ID)).willReturn(Optional.empty());
            given(userRepository.findById(viewer.getId())).willReturn(Optional.of(viewer));

            RewardedAdVerification saved = useCase.verifyAndRecord(
                            callback(viewer.getId().toString(), customData()))
                    .orElseThrow();

            assertThat(saved.getTransactionId()).isEqualTo(TRANSACTION_ID);
            assertThat(saved.isSignatureVerified()).isTrue();
            assertThat(saved.getLoginUser()).isEqualTo(viewer);
            assertThat(saved.getDoorAdId()).isEqualTo(doorAdId);
            assertThat(saved.getDeleteSource()).isEqualTo(DeleteSource.FEED);
            assertThat(saved.getRewardAmount()).isEqualTo(1);
            assertThat(saved.getSsvTimestamp()).isEqualTo(1_757_000_000_000L);
        }

        @Test
        @DisplayName("서명이 틀리면 아무것도 저장하지 않고 빈 결과를 돌려준다 — 인증 없는 경로라 실패까지 남기면 누구나 표를 불릴 수 있다")
        void invalidSignatureIsNotRecorded() {
            givenSignatureValid(false);

            assertThat(useCase.verifyAndRecord(callback(viewer.getId().toString(), customData())))
                    .isEmpty();

            verifyNoInteractions(loader);
            verifyNoInteractions(saver);
        }

        @Test
        @DisplayName("서명을 먼저 본다 — 조회조차 하지 않는다")
        void signatureIsCheckedBeforeAnyLookup() {
            givenSignatureValid(false);

            useCase.verifyAndRecord(callback(viewer.getId().toString(), customData()));

            verifyNoInteractions(userRepository);
        }
    }

    @Nested
    @DisplayName("허용 ad unit")
    class AdUnitAllowlist {

        @Test
        @DisplayName("목록에 없는 ad unit 의 콜백은 서명이 맞아도 저장하지 않는다 — 다른 AdMob 앱이 우리 URL 을 등록할 수 있다")
        void foreignAdUnitIsNotRecorded() {
            givenSignatureValid(true);
            useCase = useCaseAllowing(List.of("9999999999"));

            assertThat(useCase.verifyAndRecord(callback(viewer.getId().toString(), customData())))
                    .isEmpty();

            verifyNoInteractions(loader);
            verifyNoInteractions(saver);
        }

        @Test
        @DisplayName("목록에 있는 ad unit 의 콜백은 기록한다")
        void allowedAdUnitIsRecorded() {
            givenSignatureValid(true);
            useCase = useCaseAllowing(List.of("1234567890"));
            given(loader.loadByTransactionId(TRANSACTION_ID)).willReturn(Optional.empty());
            given(userRepository.findById(viewer.getId())).willReturn(Optional.of(viewer));

            assertThat(useCase.verifyAndRecord(callback(viewer.getId().toString(), customData())))
                    .isPresent();
        }
    }

    @Nested
    @DisplayName("멱등")
    class Idempotency {

        @Test
        @DisplayName("같은 transaction_id 가 다시 오면 저장하지 않고 있던 기록을 돌려준다")
        void duplicateCallbackReturnsExisting() {
            givenSignatureValid(true);
            RewardedAdVerification existing = RewardedAdVerification.builder()
                    .id(UUID.randomUUID())
                    .transactionId(TRANSACTION_ID)
                    .loginUser(viewer)
                    .doorAdId(doorAdId)
                    .signatureVerified(Boolean.TRUE)
                    .build();
            given(loader.loadByTransactionId(TRANSACTION_ID)).willReturn(Optional.of(existing));

            RewardedAdVerification result = useCase.verifyAndRecord(
                            callback(viewer.getId().toString(), customData()))
                    .orElseThrow();

            assertThat(result).isSameAs(existing);
            verify(saver, never()).execute(any());
        }
    }

    @Nested
    @DisplayName("user_id 잇기")
    class UserResolution {

        @Test
        @DisplayName("UUID 가 아닌 user_id 는 사용자를 비운 채 기록한다 — 그 리워드는 쓸 수 없게 된다")
        void malformedUserIdIsStoredWithoutUser() {
            givenSignatureValid(true);
            given(loader.loadByTransactionId(TRANSACTION_ID)).willReturn(Optional.empty());

            RewardedAdVerification saved = useCase.verifyAndRecord(callback("not-a-uuid", customData()))
                    .orElseThrow();

            assertThat(saved.getLoginUser()).isNull();
            assertThat(saved.getTransactionId()).isEqualTo(TRANSACTION_ID);
        }

        @Test
        @DisplayName("없는 사용자도 기록은 남긴다 — 거절하면 Google 이 영영 재시도하고 흔적도 없다")
        void unknownUserIsStoredWithoutUser() {
            givenSignatureValid(true);
            given(loader.loadByTransactionId(TRANSACTION_ID)).willReturn(Optional.empty());
            UUID goneUserId = UUID.randomUUID();
            given(userRepository.findById(goneUserId)).willReturn(Optional.empty());

            RewardedAdVerification saved = useCase.verifyAndRecord(callback(goneUserId.toString(), customData()))
                    .orElseThrow();

            assertThat(saved.getLoginUser()).isNull();
        }

        @Test
        @DisplayName("user_id 가 아예 없어도 기록한다 — SSV 옵션을 넣지 않은 예전 앱 빌드가 이렇다")
        void missingUserIdIsStoredWithoutUser() {
            givenSignatureValid(true);
            given(loader.loadByTransactionId(TRANSACTION_ID)).willReturn(Optional.empty());

            RewardedAdVerification saved =
                    useCase.verifyAndRecord(callback(null, customData())).orElseThrow();

            assertThat(saved.getLoginUser()).isNull();
            verifyNoInteractions(userRepository);
        }
    }

    @Nested
    @DisplayName("custom_data")
    class CustomData {

        @Test
        @DisplayName("깨진 custom_data 도 기록한다 — 대상 전단지가 비어 그 리워드는 쓸 수 없다")
        void malformedCustomDataIsStored() {
            givenSignatureValid(true);
            given(loader.loadByTransactionId(TRANSACTION_ID)).willReturn(Optional.empty());
            given(userRepository.findById(viewer.getId())).willReturn(Optional.of(viewer));

            RewardedAdVerification saved = useCase.verifyAndRecord(
                            callback(viewer.getId().toString(), "not json"))
                    .orElseThrow();

            assertThat(saved.getDoorAdId()).isNull();
            assertThat(saved.getPurchaseType()).isNull();
            assertThat(saved.getCustomData()).isEqualTo("not json");
        }

        @Test
        @DisplayName("기능 구분과 대상을 칼럼으로 옮겨 둔다 — 소비 조회가 JSON 을 뒤지지 않게 한다")
        void purchaseTypeAndTargetAreStoredAsColumns() {
            givenSignatureValid(true);
            given(loader.loadByTransactionId(TRANSACTION_ID)).willReturn(Optional.empty());
            given(userRepository.findById(viewer.getId())).willReturn(Optional.of(viewer));

            UUID targetUserId = UUID.randomUUID();
            RewardedAdVerification saved = useCase.verifyAndRecord(callback(
                            viewer.getId().toString(),
                            "{\"purchaseType\":\"POSTIT_ATTACH\",\"targetUserId\":\"" + targetUserId + "\"}"))
                    .orElseThrow();

            assertThat(saved.getPurchaseType()).isEqualTo(RewardPurchaseType.POSTIT_ATTACH);
            assertThat(saved.getTargetUserId()).isEqualTo(targetUserId);
            assertThat(saved.getDoorAdId()).isNull();
        }

        @Test
        @DisplayName("purchaseType 없이 doorAdId 만 온 예전 앱의 콜백은 전단지 삭제로 남는다")
        void legacyCallbackIsStoredAsDoorAdDelete() {
            givenSignatureValid(true);
            given(loader.loadByTransactionId(TRANSACTION_ID)).willReturn(Optional.empty());
            given(userRepository.findById(viewer.getId())).willReturn(Optional.of(viewer));

            RewardedAdVerification saved = useCase.verifyAndRecord(
                            callback(viewer.getId().toString(), customData()))
                    .orElseThrow();

            assertThat(saved.getPurchaseType()).isEqualTo(RewardPurchaseType.DOOR_AD_DELETE);
            assertThat(saved.getDoorAdId()).isEqualTo(doorAdId);
        }

        @Test
        @DisplayName("컬럼 상한을 넘는 custom_data 는 잘라서 남긴다 — 길다는 이유로 콜백을 잃지 않는다")
        void oversizedCustomDataIsTruncated() {
            givenSignatureValid(true);
            given(loader.loadByTransactionId(TRANSACTION_ID)).willReturn(Optional.empty());
            given(userRepository.findById(viewer.getId())).willReturn(Optional.of(viewer));

            String oversized = "{\"doorAdId\":\"" + doorAdId + "\",\"pad\":\"" + "x".repeat(600) + "\"}";

            useCase.verifyAndRecord(callback(viewer.getId().toString(), oversized));

            ArgumentCaptor<RewardedAdVerification> captor = ArgumentCaptor.forClass(RewardedAdVerification.class);
            verify(saver).execute(captor.capture());

            assertThat(captor.getValue().getCustomData()).hasSize(RewardedAdVerification.MAX_CUSTOM_DATA_LENGTH);
            // 잘린 것은 저장용 원문뿐이고, 대상 전단지는 자르기 전 값에서 이미 뽑아 두었다.
            assertThat(captor.getValue().getDoorAdId()).isEqualTo(doorAdId);
        }
    }
}
