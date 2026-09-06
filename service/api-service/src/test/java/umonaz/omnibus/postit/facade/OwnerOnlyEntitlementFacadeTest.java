package umonaz.omnibus.postit.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.postit.domain.model.entity.OwnerOnlyEntitlement;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyEligibility;
import umonaz.omnibus.postit.domain.projection.OwnerOnlyPurchase;
import umonaz.omnibus.postit.exception.OwnerOnlyPaymentAlreadyUsedException;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementChecker;
import umonaz.omnibus.postit.repository.OwnerOnlyEntitlementRepository;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("OwnerOnlyEntitlementFacade — 「문 주인에게만 공개」 유료 권한 구매·사전 확인")
class OwnerOnlyEntitlementFacadeTest {

    @Mock
    private OwnerOnlyEntitlementRepository ownerOnlyEntitlementRepository;

    @Mock
    private OwnerOnlyEntitlementChecker ownerOnlyEntitlementChecker;

    @Mock
    private RelationLoader relationLoader;

    @Mock
    private UserRepository userRepository;

    private OwnerOnlyEntitlementFacade facade;

    private UUID userId;
    private UUID targetUserId;

    @BeforeEach
    void setUp() {
        facade = new OwnerOnlyEntitlementFacade(
                ownerOnlyEntitlementRepository, ownerOnlyEntitlementChecker, relationLoader, userRepository);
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
        @DisplayName("새 결제 식별자면 권한을 적립하고 granted=true 를 돌려준다")
        void newPayment_grantsCredit() {
            given(ownerOnlyEntitlementRepository.findByPaymentId("mock_0001")).willReturn(Optional.empty());
            given(userRepository.existsById(userId)).willReturn(true);
            given(userRepository.getReferenceById(userId)).willReturn(user(userId));
            given(ownerOnlyEntitlementChecker.countRemainingCredits(userId)).willReturn(1);

            OwnerOnlyPurchase result = facade.purchase(userId, "mock_0001");

            assertThat(result.granted()).isTrue();
            assertThat(result.remainingCredits()).isEqualTo(1);
            verify(ownerOnlyEntitlementRepository).save(any(OwnerOnlyEntitlement.class));
        }

        @Test
        @DisplayName("같은 사용자가 같은 결제 식별자로 다시 보내면 적립하지 않고 잔여만 돌려준다")
        void samePaymentBySameUser_isIdempotent() {
            given(ownerOnlyEntitlementRepository.findByPaymentId("mock_0001"))
                    .willReturn(Optional.of(OwnerOnlyEntitlement.purchased(user(userId), "mock_0001")));
            given(ownerOnlyEntitlementChecker.countRemainingCredits(userId)).willReturn(1);

            OwnerOnlyPurchase result = facade.purchase(userId, "mock_0001");

            assertThat(result.granted()).isFalse();
            assertThat(result.remainingCredits()).isEqualTo(1);
            verify(ownerOnlyEntitlementRepository, never()).save(any());
        }

        @Test
        @DisplayName("다른 사용자가 이미 쓴 결제 식별자는 postIt-009 로 거절한다")
        void paymentUsedByAnotherUser_throws() {
            given(ownerOnlyEntitlementRepository.findByPaymentId("mock_0001"))
                    .willReturn(Optional.of(OwnerOnlyEntitlement.purchased(user(UUID.randomUUID()), "mock_0001")));

            assertThatThrownBy(() -> facade.purchase(userId, "mock_0001"))
                    .isInstanceOf(OwnerOnlyPaymentAlreadyUsedException.class);

            verify(ownerOnlyEntitlementRepository, never()).save(any());
        }

        @Test
        @DisplayName("없는 사용자면 적립하지 않는다")
        void unknownUser_throws() {
            given(ownerOnlyEntitlementRepository.findByPaymentId("mock_0001")).willReturn(Optional.empty());
            given(userRepository.existsById(userId)).willReturn(false);

            assertThatThrownBy(() -> facade.purchase(userId, "mock_0001")).isInstanceOf(UserNotFoundException.class);

            verify(ownerOnlyEntitlementRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("사전 확인")
    class Eligibility {

        @Test
        @DisplayName("인연이면 권한이 없어도 작성 가능으로 답한다")
        void inyeon_canWriteWithoutCredit() {
            Users author = user(userId);
            given(userRepository.findById(userId)).willReturn(Optional.of(author));
            given(ownerOnlyEntitlementChecker.countRemainingCredits(userId)).willReturn(0);
            given(ownerOnlyEntitlementChecker.hasOwnerOnlyVisibilityEntitlement(author))
                    .willReturn(false);
            given(relationLoader.existsAcceptedBetween(userId, targetUserId)).willReturn(true);

            OwnerOnlyEligibility result = facade.checkEligibility(userId, targetUserId);

            assertThat(result.canWriteOwnerOnly()).isTrue();
            assertThat(result.inyeon()).isTrue();
            assertThat(result.entitled()).isFalse();
            assertThat(result.remainingCredits()).isZero();
        }

        @Test
        @DisplayName("비인연이라도 남은 권한이 있으면 작성 가능으로 답한다")
        void nonInyeonWithCredit_canWrite() {
            given(userRepository.findById(userId)).willReturn(Optional.of(user(userId)));
            given(ownerOnlyEntitlementChecker.countRemainingCredits(userId)).willReturn(2);
            given(relationLoader.existsAcceptedBetween(userId, targetUserId)).willReturn(false);

            OwnerOnlyEligibility result = facade.checkEligibility(userId, targetUserId);

            assertThat(result.canWriteOwnerOnly()).isTrue();
            assertThat(result.inyeon()).isFalse();
            assertThat(result.entitled()).isTrue();
            assertThat(result.remainingCredits()).isEqualTo(2);
        }

        @Test
        @DisplayName("비인연이고 권한도 없으면 작성 불가로 답한다 — 앱이 구매 다이얼로그를 띄우는 자리다")
        void nonInyeonWithoutCredit_cannotWrite() {
            Users author = user(userId);
            given(userRepository.findById(userId)).willReturn(Optional.of(author));
            given(ownerOnlyEntitlementChecker.countRemainingCredits(userId)).willReturn(0);
            given(ownerOnlyEntitlementChecker.hasOwnerOnlyVisibilityEntitlement(author))
                    .willReturn(false);
            given(relationLoader.existsAcceptedBetween(userId, targetUserId)).willReturn(false);

            OwnerOnlyEligibility result = facade.checkEligibility(userId, targetUserId);

            assertThat(result.canWriteOwnerOnly()).isFalse();
            assertThat(result.inyeon()).isFalse();
            assertThat(result.entitled()).isFalse();
        }

        @Test
        @DisplayName("잔여가 0 이어도 무제한 사용자면 작성 가능으로 답한다")
        void unlimitedPlanWithoutCredit_canWrite() {
            Users author = user(userId);
            given(userRepository.findById(userId)).willReturn(Optional.of(author));
            given(ownerOnlyEntitlementChecker.countRemainingCredits(userId)).willReturn(0);
            given(ownerOnlyEntitlementChecker.hasOwnerOnlyVisibilityEntitlement(author))
                    .willReturn(true);
            given(relationLoader.existsAcceptedBetween(userId, targetUserId)).willReturn(false);

            OwnerOnlyEligibility result = facade.checkEligibility(userId, targetUserId);

            assertThat(result.canWriteOwnerOnly()).isTrue();
            assertThat(result.entitled()).isTrue();
            assertThat(result.remainingCredits()).isZero();
        }
    }
}
