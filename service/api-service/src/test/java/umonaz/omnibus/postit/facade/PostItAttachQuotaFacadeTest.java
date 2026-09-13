package umonaz.omnibus.postit.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.postit.domain.model.entity.PostItAttachCredit;
import umonaz.omnibus.postit.domain.projection.PostItAttachEligibility;
import umonaz.omnibus.postit.domain.projection.PostItAttachPurchase;
import umonaz.omnibus.postit.exception.AttachOwnDoorForBiddenException;
import umonaz.omnibus.postit.exception.PostItPaymentAlreadyUsedException;
import umonaz.omnibus.postit.quota.PostItAttachQuota;
import umonaz.omnibus.postit.repository.PostItAttachCreditRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("PostItAttachQuotaFacade — 일일 작성 한도 사전 확인·추가 작성 구매")
class PostItAttachQuotaFacadeTest {

    @Mock
    private PostItAttachQuota postItAttachQuota;

    @Mock
    private PostItAttachCreditRepository postItAttachCreditRepository;

    @Mock
    private UserRepository userRepository;

    private PostItAttachQuotaFacade facade;

    private UUID userId;
    private UUID targetUserId;

    @BeforeEach
    void setUp() {
        facade = new PostItAttachQuotaFacade(postItAttachQuota, postItAttachCreditRepository, userRepository);
        userId = UUID.randomUUID();
        targetUserId = UUID.randomUUID();
    }

    private Users user(final UUID id) {
        return Users.builder().id(id).name("사용자").build();
    }

    @Nested
    @DisplayName("구매")
    class Purchase {

        @Test
        @DisplayName("새 결제 식별자면 이 문에 크레딧을 적립하고 granted=true 를 돌려준다")
        void newPayment_grantsCredit() {
            given(postItAttachCreditRepository.findByPaymentId("mock_0001")).willReturn(Optional.empty());
            given(userRepository.existsById(targetUserId)).willReturn(true);
            given(userRepository.getReferenceById(userId)).willReturn(user(userId));
            given(userRepository.getReferenceById(targetUserId)).willReturn(user(targetUserId));
            given(postItAttachQuota.countPaidCredits(userId, targetUserId)).willReturn(1);

            PostItAttachPurchase result = facade.purchaseExtraAttach(userId, targetUserId, "mock_0001");

            assertThat(result).isEqualTo(PostItAttachPurchase.granted(1));
            verify(postItAttachCreditRepository).save(any(PostItAttachCredit.class));
        }

        @Test
        @DisplayName("같은 사람·같은 문의 같은 결제 식별자면 적립 없이 잔여만 돌려준다(멱등)")
        void sameRetry_doesNotGrantAgain() {
            given(postItAttachCreditRepository.findByPaymentId("mock_0001"))
                    .willReturn(
                            Optional.of(PostItAttachCredit.purchased(user(userId), user(targetUserId), "mock_0001")));
            given(postItAttachQuota.countPaidCredits(userId, targetUserId)).willReturn(1);

            PostItAttachPurchase result = facade.purchaseExtraAttach(userId, targetUserId, "mock_0001");

            assertThat(result).isEqualTo(PostItAttachPurchase.alreadyGranted(1));
            verify(postItAttachCreditRepository, never()).save(any());
        }

        @Test
        @DisplayName("다른 사용자가 쓴 결제 식별자는 postIt-009")
        void otherUsersPayment_rejected() {
            given(postItAttachCreditRepository.findByPaymentId("mock_0001"))
                    .willReturn(Optional.of(
                            PostItAttachCredit.purchased(user(UUID.randomUUID()), user(targetUserId), "mock_0001")));

            assertThatThrownBy(() -> facade.purchaseExtraAttach(userId, targetUserId, "mock_0001"))
                    .isInstanceOf(PostItPaymentAlreadyUsedException.class);
            verify(postItAttachCreditRepository, never()).save(any());
        }

        @Test
        @DisplayName("같은 사용자라도 다른 문에 쓴 결제 식별자는 postIt-009 — 크레딧이 문에 묶인다")
        void sameUserOtherDoor_rejected() {
            given(postItAttachCreditRepository.findByPaymentId("mock_0001"))
                    .willReturn(Optional.of(
                            PostItAttachCredit.purchased(user(userId), user(UUID.randomUUID()), "mock_0001")));

            assertThatThrownBy(() -> facade.purchaseExtraAttach(userId, targetUserId, "mock_0001"))
                    .isInstanceOf(PostItPaymentAlreadyUsedException.class);
        }

        @Test
        @DisplayName("자기 문에 쓸 크레딧은 살 수 없다(postIt-002)")
        void selfTarget_rejected() {
            given(postItAttachCreditRepository.findByPaymentId("mock_0001")).willReturn(Optional.empty());

            assertThatThrownBy(() -> facade.purchaseExtraAttach(userId, userId, "mock_0001"))
                    .isInstanceOf(AttachOwnDoorForBiddenException.class);
            verify(postItAttachCreditRepository, never()).save(any());
        }

        @Test
        @DisplayName("없는 사용자의 문이면 USER-003")
        void unknownTarget_rejected() {
            given(postItAttachCreditRepository.findByPaymentId("mock_0001")).willReturn(Optional.empty());
            given(userRepository.existsById(targetUserId)).willReturn(false);

            assertThatThrownBy(() -> facade.purchaseExtraAttach(userId, targetUserId, "mock_0001"))
                    .isInstanceOf(UserNotFoundException.class);
            verify(postItAttachCreditRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("사전 확인")
    class Eligibility {

        @Test
        @DisplayName("한도 판정을 그대로 돌려준다 — 저장과 같은 규칙을 탄다")
        void delegatesToQuota() {
            PostItAttachEligibility expected = new PostItAttachEligibility(false, false, 0, 0);
            given(userRepository.existsById(targetUserId)).willReturn(true);
            given(postItAttachQuota.evaluate(userId, targetUserId)).willReturn(expected);

            assertThat(facade.checkEligibility(userId, targetUserId)).isEqualTo(expected);
        }

        @Test
        @DisplayName("자기 문이면 postIt-002")
        void selfTarget_rejected() {
            assertThatThrownBy(() -> facade.checkEligibility(userId, userId))
                    .isInstanceOf(AttachOwnDoorForBiddenException.class);
            verifyNoInteractions(postItAttachQuota);
        }

        @Test
        @DisplayName("없는 사용자면 USER-003")
        void unknownTarget_rejected() {
            given(userRepository.existsById(targetUserId)).willReturn(false);

            assertThatThrownBy(() -> facade.checkEligibility(userId, targetUserId))
                    .isInstanceOf(UserNotFoundException.class);
            verifyNoInteractions(postItAttachQuota);
        }
    }
}
