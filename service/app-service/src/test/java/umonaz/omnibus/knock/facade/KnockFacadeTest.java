package umonaz.omnibus.knock.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.exception.RewardTransactionNotFoundException;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.event.PushCategory;
import umonaz.omnibus.event.PushRequestedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.knock.exception.KnockExpiredException;
import umonaz.omnibus.knock.exception.KnockNotFoundException;
import umonaz.omnibus.knock.exception.KnockNotOwnedException;
import umonaz.omnibus.knock.exception.PaymentAlreadyUsedException;
import umonaz.omnibus.knock.exception.SelfKnockException;
import umonaz.omnibus.knock.projection.KnockEligibility;
import umonaz.omnibus.knock.projection.KnockNotification;
import umonaz.omnibus.knock.projection.KnockResult;
import umonaz.omnibus.knock.projection.VisitAccess;
import umonaz.omnibus.knock.rdb.entity.Knock;
import umonaz.omnibus.knock.repository.KnockRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.UserNotFoundException;
import umonaz.omnibus.users.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("KnockFacade")
class KnockFacadeTest {

    @Mock
    private KnockRepository knockRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EventPublisher eventPublisher;

    @Mock
    private RewardedAdVerificationGuard rewardedAdVerificationGuard;

    @InjectMocks
    private KnockFacade knockFacade;

    private final UUID knockerUserId = UUID.randomUUID();
    private final UUID doorOwnerUserId = UUID.randomUUID();
    private final UUID knockId = UUID.randomUUID();

    private Users knocker() {
        return Users.builder()
                .id(knockerUserId)
                .name("노크한 사람")
                .userCode("APPLE-0042")
                .build();
    }

    private Users doorOwner() {
        return Users.builder()
                .id(doorOwnerUserId)
                .name("문 주인")
                .userCode("EUGENE-0001")
                .build();
    }

    private Knock knockAt(final ZonedDateTime now) {
        return Knock.free(knocker(), doorOwner(), now).toBuilder().id(knockId).build();
    }

    private Knock freshKnock() {
        return knockAt(ZonedDateTime.now(Knock.KNOCK_ZONE));
    }

    private void givenTargetExists() {
        given(userRepository.existsById(doorOwnerUserId)).willReturn(true);
    }

    private void givenUserReferences() {
        given(userRepository.getReferenceById(knockerUserId)).willReturn(knocker());
        given(userRepository.getReferenceById(doorOwnerUserId)).willReturn(doorOwner());
    }

    @Nested
    @DisplayName("노크 가능 여부 조회")
    class CheckEligibility {

        @Test
        @DisplayName("오늘 무료 노크를 쓰지 않았으면 오버레이도 열 수 있다")
        void allowsWhenFreeKnockLeft() {
            given(knockRepository.existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(
                            knockerUserId, doorOwnerUserId, LocalDate.now(Knock.KNOCK_ZONE)))
                    .willReturn(false);

            KnockEligibility eligibility = knockFacade.checkEligibility(knockerUserId, doorOwnerUserId);

            assertThat(eligibility.canKnockFreeToday()).isTrue();
            assertThat(eligibility.canOpenOverlay()).isTrue();
        }

        @Test
        @DisplayName("오늘 무료 노크를 이미 썼으면 둘 다 막힌다")
        void deniesWhenFreeKnockUsed() {
            given(knockRepository.existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(
                            knockerUserId, doorOwnerUserId, LocalDate.now(Knock.KNOCK_ZONE)))
                    .willReturn(true);

            KnockEligibility eligibility = knockFacade.checkEligibility(knockerUserId, doorOwnerUserId);

            assertThat(eligibility.canKnockFreeToday()).isFalse();
            assertThat(eligibility.canOpenOverlay()).isFalse();
        }

        @Test
        @DisplayName("자기 자신은 조회 단계에서 막는다")
        void rejectsSelf() {
            assertThatThrownBy(() -> knockFacade.checkEligibility(knockerUserId, knockerUserId))
                    .isInstanceOf(SelfKnockException.class);

            then(knockRepository).shouldHaveNoInteractions();
        }
    }

    @Nested
    @DisplayName("노크 실행")
    class SendKnock {

        @Test
        @DisplayName("무료가 남아 있으면 오늘 날짜를 남기고 저장한다")
        void savesFreeKnock() {
            givenTargetExists();
            given(knockRepository.existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(
                            eq(knockerUserId), eq(doorOwnerUserId), any(LocalDate.class)))
                    .willReturn(false);
            givenUserReferences();
            given(knockRepository.save(any(Knock.class))).willReturn(freshKnock());

            KnockResult result = knockFacade.knock(knockerUserId, doorOwnerUserId, null);

            assertThat(result.requiresPayment()).isFalse();
            assertThat(result.knockNotificationId()).isEqualTo(knockId);
            assertThat(result.blockedNoNotification()).isFalse();
        }

        @Test
        @DisplayName("무료를 다 썼으면 저장하지 않고 결제가 필요하다고 알린다")
        void asksForPaymentWhenFreeKnockUsed() {
            givenTargetExists();
            given(knockRepository.existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(
                            eq(knockerUserId), eq(doorOwnerUserId), any(LocalDate.class)))
                    .willReturn(true);

            KnockResult result = knockFacade.knock(knockerUserId, doorOwnerUserId, null);

            assertThat(result.requiresPayment()).isTrue();
            assertThat(result.knockNotificationId()).isNull();
            then(knockRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("결제 식별자가 있으면 무료 소진 여부와 무관하게 저장한다")
        void savesPaidKnock() {
            givenTargetExists();
            given(knockRepository.findByPaymentId("pg_0001")).willReturn(Optional.empty());
            givenUserReferences();
            given(knockRepository.save(any(Knock.class))).willReturn(freshKnock());

            KnockResult result = knockFacade.knock(knockerUserId, doorOwnerUserId, "pg_0001");

            assertThat(result.requiresPayment()).isFalse();
            assertThat(result.knockNotificationId()).isEqualTo(knockId);
            then(knockRepository).should(never()).existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(any(), any(), any());
        }

        @Test
        @DisplayName("같은 결제로 다시 요청해도 노크는 하나만 남는다")
        void isIdempotentPerPayment() {
            givenTargetExists();
            given(knockRepository.findByPaymentId("pg_0001")).willReturn(Optional.of(freshKnock()));

            KnockResult result = knockFacade.knock(knockerUserId, doorOwnerUserId, "pg_0001");

            assertThat(result.knockNotificationId()).isEqualTo(knockId);
            then(knockRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("남이 쓴 결제 식별자는 거절한다")
        void rejectsPaymentUsedByOthers() {
            givenTargetExists();
            given(knockRepository.findByPaymentId("pg_0001"))
                    .willReturn(Optional.of(Knock.free(
                            Users.builder().id(UUID.randomUUID()).build(),
                            doorOwner(),
                            ZonedDateTime.now(Knock.KNOCK_ZONE))));

            assertThatThrownBy(() -> knockFacade.knock(knockerUserId, doorOwnerUserId, "pg_0001"))
                    .isInstanceOf(PaymentAlreadyUsedException.class);

            then(knockRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("자기 자신에게는 노크할 수 없다")
        void rejectsSelfKnock() {
            assertThatThrownBy(() -> knockFacade.knock(knockerUserId, knockerUserId, null))
                    .isInstanceOf(SelfKnockException.class);

            then(userRepository).shouldHaveNoInteractions();
            then(knockRepository).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("없는 사용자에게는 노크할 수 없다")
        void rejectsUnknownTarget() {
            given(userRepository.existsById(doorOwnerUserId)).willReturn(false);

            assertThatThrownBy(() -> knockFacade.knock(knockerUserId, doorOwnerUserId, null))
                    .isInstanceOf(UserNotFoundException.class);

            then(knockRepository).should(never()).save(any());
        }
    }

    @Nested
    @DisplayName("푸시 요청")
    class PushRequest {

        @Test
        @DisplayName("노크를 저장하면 문 주인에게 KNOCK_RECEIVED 를 요청한다 — 알림 id 가 곧 노크 id 다")
        void 노크_저장시_요청() {
            givenTargetExists();
            given(knockRepository.existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(
                            eq(knockerUserId), eq(doorOwnerUserId), any(LocalDate.class)))
                    .willReturn(false);
            givenUserReferences();
            given(knockRepository.save(any(Knock.class))).willReturn(freshKnock());

            knockFacade.knock(knockerUserId, doorOwnerUserId, null);

            then(eventPublisher)
                    .should()
                    .publish(new PushRequestedEvent(
                            PushCategory.KNOCK_RECEIVED, doorOwnerUserId, knockerUserId, knockId, knockId));
        }

        @Test
        @DisplayName("무료를 다 써 저장하지 않은 요청은 푸시도 요청하지 않는다 — 결제 화면으로 넘어갈 뿐 노크는 없었다")
        void 결제필요면_요청없음() {
            givenTargetExists();
            given(knockRepository.existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(
                            eq(knockerUserId), eq(doorOwnerUserId), any(LocalDate.class)))
                    .willReturn(true);

            knockFacade.knock(knockerUserId, doorOwnerUserId, null);

            then(eventPublisher).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("같은 결제로 다시 들어온 노크는 푸시를 다시 요청하지 않는다 — 노크 한 번에 잠금화면은 한 번만 울린다")
        void 결제_재시도면_요청없음() {
            givenTargetExists();
            given(knockRepository.findByPaymentId("pg_0001")).willReturn(Optional.of(freshKnock()));

            knockFacade.knock(knockerUserId, doorOwnerUserId, "pg_0001");

            then(eventPublisher).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("허가하면 노크한 사람에게 KNOCK_VISIT_GRANTED 를 요청한다 — 일으킨 사람은 문을 열어 준 주인이다")
        void 허가시_요청() {
            given(knockRepository.findWithUsersById(knockId)).willReturn(Optional.of(freshKnock()));

            knockFacade.grant(doorOwnerUserId, knockId);

            then(eventPublisher)
                    .should()
                    .publish(new PushRequestedEvent(
                            PushCategory.KNOCK_VISIT_GRANTED, knockerUserId, doorOwnerUserId, knockId, knockId));
        }

        @Test
        @DisplayName("허가가 거절되면 푸시도 요청하지 않는다")
        void 허가_실패면_요청없음() {
            given(knockRepository.findWithUsersById(knockId))
                    .willReturn(Optional.of(
                            knockAt(ZonedDateTime.now(Knock.KNOCK_ZONE).minusHours(25))));

            assertThatThrownBy(() -> knockFacade.grant(doorOwnerUserId, knockId))
                    .isInstanceOf(KnockExpiredException.class);

            then(eventPublisher).shouldHaveNoInteractions();
        }
    }

    @Nested
    @DisplayName("알림 목록 조회")
    class FindNotifications {

        @Test
        @DisplayName("받은 노크는 노크한 사람을 상대로 내려준다")
        void mapsKnockerSide() {
            given(knockRepository.findReceivedKnocks(eq(doorOwnerUserId), any(LocalDateTime.class)))
                    .willReturn(List.of(freshKnock()));

            List<KnockNotification> received = knockFacade.findReceivedKnocks(doorOwnerUserId);

            assertThat(received).extracting(KnockNotification::userId).containsExactly(knockerUserId);
            assertThat(received).extracting(KnockNotification::name).containsExactly("노크한 사람");
            assertThat(received.getFirst().expiresAt())
                    .isEqualTo(received.getFirst().occurredAt().plusHours(24));
            assertThat(received.getFirst().grantedAt()).isNull();
            assertThat(received.getFirst().visitExpiresAt()).isNull();
        }

        @Test
        @DisplayName("허가한 노크는 목록에 남긴 채 허가 시각과 방문 기한을 함께 싣는다")
        void keepsGrantedKnockWithGrantState() {
            ZonedDateTime now = ZonedDateTime.now(Knock.KNOCK_ZONE);
            Knock granted = knockAt(now);
            granted.grantBy(doorOwnerUserId, now);
            given(knockRepository.findReceivedKnocks(eq(doorOwnerUserId), any(LocalDateTime.class)))
                    .willReturn(List.of(granted));

            List<KnockNotification> received = knockFacade.findReceivedKnocks(doorOwnerUserId);

            assertThat(received).hasSize(1);
            assertThat(received.getFirst().occurredAt()).isEqualTo(granted.getKnockedAt());
            assertThat(received.getFirst().expiresAt()).isEqualTo(granted.getExpiresAt());
            assertThat(received.getFirst().grantedAt()).isEqualTo(granted.getGrantedAt());
            assertThat(received.getFirst().visitExpiresAt())
                    .isEqualTo(granted.getGrantedAt().plusHours(24));
        }

        @Test
        @DisplayName("방문 허가는 문 주인을 상대로 내려준다")
        void mapsDoorOwnerSide() {
            Knock granted = freshKnock();
            granted.grantBy(doorOwnerUserId, ZonedDateTime.now(Knock.KNOCK_ZONE));
            given(knockRepository.findVisitGrants(eq(knockerUserId), any(LocalDateTime.class)))
                    .willReturn(List.of(granted));

            List<KnockNotification> grants = knockFacade.findVisitGrants(knockerUserId);

            assertThat(grants).extracting(KnockNotification::userId).containsExactly(doorOwnerUserId);
            assertThat(grants).extracting(KnockNotification::name).containsExactly("문 주인");
        }
    }

    @Nested
    @DisplayName("방문 허가")
    class GrantVisit {

        @Test
        @DisplayName("허가하면 방문하게 될 사람을 돌려준다")
        void respondsVisitor() {
            given(knockRepository.findWithUsersById(knockId)).willReturn(Optional.of(freshKnock()));

            KnockNotification granted = knockFacade.grant(doorOwnerUserId, knockId);

            assertThat(granted.knockId()).isEqualTo(knockId);
            assertThat(granted.userId()).isEqualTo(knockerUserId);
            assertThat(granted.expiresAt()).isEqualTo(granted.occurredAt().plusHours(24));
        }

        @Test
        @DisplayName("없는 노크는 허가할 수 없다")
        void rejectsMissingKnock() {
            given(knockRepository.findWithUsersById(knockId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> knockFacade.grant(doorOwnerUserId, knockId))
                    .isInstanceOf(KnockNotFoundException.class);
        }

        @Test
        @DisplayName("응답 기한이 지난 노크는 목록에서 사라지기 전이라도 허가할 수 없다")
        void rejectsExpiredKnock() {
            given(knockRepository.findWithUsersById(knockId))
                    .willReturn(Optional.of(
                            knockAt(ZonedDateTime.now(Knock.KNOCK_ZONE).minusHours(25))));

            assertThatThrownBy(() -> knockFacade.grant(doorOwnerUserId, knockId))
                    .isInstanceOf(KnockExpiredException.class);
        }

        @Test
        @DisplayName("문 주인이 아니면 허가할 수 없다")
        void rejectsNonOwner() {
            given(knockRepository.findWithUsersById(knockId)).willReturn(Optional.of(freshKnock()));

            assertThatThrownBy(() -> knockFacade.grant(knockerUserId, knockId))
                    .isInstanceOf(KnockNotOwnedException.class);
        }
    }

    @Nested
    @DisplayName("알림 삭제")
    class DeleteNotification {

        @Test
        @DisplayName("지운 사람 쪽만 지워진다")
        void deletesOnlyOneSide() {
            Knock knock = freshKnock();
            given(knockRepository.findById(knockId)).willReturn(Optional.of(knock));

            knockFacade.deleteNotification(doorOwnerUserId, knockId);

            assertThat(knock.getOwnerDeletedAt()).isNotNull();
            assertThat(knock.getKnockerDeletedAt()).isNull();
        }

        @Test
        @DisplayName("나와 무관한 알림은 지울 수 없다")
        void rejectsStranger() {
            given(knockRepository.findById(knockId)).willReturn(Optional.of(freshKnock()));

            assertThatThrownBy(() -> knockFacade.deleteNotification(UUID.randomUUID(), knockId))
                    .isInstanceOf(KnockNotOwnedException.class);
        }
    }

    @Nested
    @DisplayName("방문 가능 여부 조회")
    class CheckVisitAccess {

        @Test
        @DisplayName("허가가 살아 있으면 남은 시간을 함께 내려준다")
        void respondsRemainingSeconds() {
            given(knockRepository.findLatestVisitExpiresAt(
                            eq(knockerUserId), eq(doorOwnerUserId), any(LocalDateTime.class)))
                    .willReturn(Optional.of(LocalDateTime.now(Knock.KNOCK_ZONE).plusHours(1)));

            VisitAccess visitAccess = knockFacade.checkVisitAccess(knockerUserId, doorOwnerUserId);

            assertThat(visitAccess.canVisit()).isTrue();
            assertThat(visitAccess.remainingSeconds()).isBetween(3500L, 3600L);
        }

        @Test
        @DisplayName("허가가 없으면 남은 시간은 0 이다")
        void respondsDeniedWithoutGrant() {
            given(knockRepository.findLatestVisitExpiresAt(
                            eq(knockerUserId), eq(doorOwnerUserId), any(LocalDateTime.class)))
                    .willReturn(Optional.empty());

            VisitAccess visitAccess = knockFacade.checkVisitAccess(knockerUserId, doorOwnerUserId);

            assertThat(visitAccess.canVisit()).isFalse();
            assertThat(visitAccess.remainingSeconds()).isZero();
        }
    }

    @Nested
    @DisplayName("유료 노크의 광고 리워드")
    class PaidKnockRewardGate {

        @Test
        @DisplayName("리워드가 없으면 노크를 만들지 않는다 — mock 문자열만으로는 추가 노크가 나가지 않는다")
        void missingReward_doesNotCreateKnock() {
            given(userRepository.existsById(doorOwnerUserId)).willReturn(true);
            given(knockRepository.findByPaymentId("mock_0001")).willReturn(Optional.empty());
            given(rewardedAdVerificationGuard.validateAndConsume(
                            eq(knockerUserId), eq(RewardPurchaseType.KNOCK), eq(doorOwnerUserId), any()))
                    .willThrow(new RewardTransactionNotFoundException());

            assertThatThrownBy(() -> knockFacade.knock(knockerUserId, doorOwnerUserId, "mock_0001"))
                    .isInstanceOf(RewardTransactionNotFoundException.class);

            then(knockRepository).should(never()).save(any());
            then(eventPublisher).should(never()).publish(any());
        }

        @Test
        @DisplayName("리워드는 이 대상 몫으로 찾는다 — A 의 문 앞에서 본 광고로 B 에게 노크할 수 없다")
        void rewardIsLookedUpForThisTarget() {
            given(userRepository.existsById(doorOwnerUserId)).willReturn(true);
            given(knockRepository.findByPaymentId("mock_0001")).willReturn(Optional.empty());
            given(userRepository.getReferenceById(knockerUserId)).willReturn(knocker());
            given(userRepository.getReferenceById(doorOwnerUserId)).willReturn(doorOwner());
            given(knockRepository.save(any())).willAnswer(invocation -> invocation.getArgument(0));

            knockFacade.knock(knockerUserId, doorOwnerUserId, "mock_0001");

            then(rewardedAdVerificationGuard)
                    .should()
                    .validateAndConsume(eq(knockerUserId), eq(RewardPurchaseType.KNOCK), eq(doorOwnerUserId), any());
        }

        @Test
        @DisplayName("무료 노크는 리워드를 묻지 않는다")
        void freeKnockDoesNotConsumeReward() {
            given(userRepository.existsById(doorOwnerUserId)).willReturn(true);
            given(knockRepository.existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(
                            eq(knockerUserId), eq(doorOwnerUserId), any(LocalDate.class)))
                    .willReturn(false);
            given(userRepository.getReferenceById(knockerUserId)).willReturn(knocker());
            given(userRepository.getReferenceById(doorOwnerUserId)).willReturn(doorOwner());
            given(knockRepository.save(any())).willAnswer(invocation -> invocation.getArgument(0));

            knockFacade.knock(knockerUserId, doorOwnerUserId, null);

            then(rewardedAdVerificationGuard).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("멱등 재시도는 리워드를 태우지 않는다 — 응답을 못 받았다고 광고를 다시 보게 하지 않는다")
        void retryDoesNotBurnReward() {
            given(userRepository.existsById(doorOwnerUserId)).willReturn(true);
            given(knockRepository.findByPaymentId("mock_0001"))
                    .willReturn(Optional.of(Knock.paid(knocker(), doorOwner(), "mock_0001", ZonedDateTime.now())));

            knockFacade.knock(knockerUserId, doorOwnerUserId, "mock_0001");

            then(rewardedAdVerificationGuard).shouldHaveNoInteractions();
        }
    }
}
