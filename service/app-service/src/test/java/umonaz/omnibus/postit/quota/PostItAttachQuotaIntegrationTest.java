package umonaz.omnibus.postit.quota;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.notification.service.DoorActivityNotifier;
import umonaz.omnibus.postit.adapter.PostItJpaSaver;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.command.param.PositionParam;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostItAttachCredit;
import umonaz.omnibus.postit.domain.projection.PostItAttachEligibility;
import umonaz.omnibus.postit.entitlement.CreditBasedOwnerOnlyEntitlement;
import umonaz.omnibus.postit.exception.OwnerOnlyVisibilityNotAllowedException;
import umonaz.omnibus.postit.exception.PostItDailyQuotaExceededException;
import umonaz.omnibus.postit.exception.PostItPaymentAlreadyUsedException;
import umonaz.omnibus.postit.facade.PostItAttachQuotaFacade;
import umonaz.omnibus.postit.repository.PostItAttachCreditRepository;
import umonaz.omnibus.postit.repository.PostItRepository;
import umonaz.omnibus.postit.usecase.RegisterPostItUseCase;
import umonaz.omnibus.postit.validator.OwnerOnlyVisibilityValidator;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.adapter.UserJpaLoader;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;

/**
 * 포스트잇 일일 작성 한도를 실제 DB 로 확인한다 — 무료 1회 → postIt-010 → 구매 → 200.
 *
 * <p>단위 테스트는 저장소를 목으로 세워 「무료 기록이 유니크 키에 걸리는가」「크레딧이 문에 묶이는가」「뒤의 검증이 막히면 쓴 기회가
 * 되돌아가는가」를 보지 못한다. 셋 다 쿼리와 트랜잭션이 정하는 것이라 여기서 태운다.
 *
 * <p>사전 확인(eligibility)과 저장 판정이 매 단계 일치하는지도 함께 본다. 요청서 완료 기준이다.
 *
 * <p>테스트 자신은 트랜잭션을 열지 않는다({@code NOT_SUPPORTED}). 테스트가 바깥 트랜잭션을 쥐고 있으면 유즈케이스가 던진
 * 예외가 그 트랜잭션을 rollback-only 로 표시해 뒤따르는 구매·재저장이 통째로 실패한다. 실제 서비스에서도 요청마다 트랜잭션이다.
 */
@DataJpaTest(
        properties = {
            "spring.flyway.enabled=false",
            "omnibus.postit.owner-only.require-entitlement=true",
            "omnibus.postit.attach-quota.enforce=true"
        })
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({
    RegisterPostItUseCase.class,
    PostItAttachQuota.class,
    PostItAttachQuotaFacade.class,
    DoorActivityNotifier.class,
    OwnerOnlyVisibilityValidator.class,
    CreditBasedOwnerOnlyEntitlement.class,
    PostItJpaSaver.class,
    UserJpaLoader.class
})
@DisplayName("포스트잇 일일 작성 한도 — 무료 1회부터 추가 구매까지")
class PostItAttachQuotaIntegrationTest {

    @Autowired
    private RegisterPostItUseCase registerPostItUseCase;

    @Autowired
    private PostItAttachQuotaFacade postItAttachQuotaFacade;

    @Autowired
    private PostItAttachCreditRepository postItAttachCreditRepository;

    @Autowired
    private PostItRepository postItRepository;

    @Autowired
    private UserRepository userRepository;

    /** 인연 판정은 관계 도메인의 일이라 기본은 「비인연」으로 고정하고, 인연 시나리오에서만 바꾼다. */
    @MockitoBean
    private RelationLoader relationLoader;

    /** 포스트잇 저장이 문 주인에게 푸시를 요청한다. 한도 흐름과 무관해 발행만 받아 둔다. */
    @MockitoBean
    private EventPublisher eventPublisher;

    /**
     * 광고 리워드 판정은 이 시나리오의 관심사가 아니다.
     *
     * <p>기본값인 {@code null} 반환이 「검증을 끈 환경에 쓸 리워드가 없다」와 같아, 요청 식별자가 그대로 멱등 키가
     * 된다. 리워드 소비 자체는 {@code RewardedAdSsvIntegrationTest} 와 {@code RewardedAdVerificationGuardTest} 가 본다.
     */
    @MockitoBean
    private RewardedAdVerificationGuard rewardedAdVerificationGuard;

    private UUID authorId;
    private UUID ownerId;

    @BeforeEach
    void setUp() {
        authorId = userRepository.save(newUser("작성자")).getId();
        ownerId = saveDoorOwner("문주인");

        given(relationLoader.existsAcceptedBetween(any(), any())).willReturn(false);
    }

    private UUID saveDoorOwner(final String name) {
        return userRepository
                .save(newUser(name).toBuilder().door(Door.builder().build()).build())
                .getId();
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

    private PostItCommand command(final Boolean visibleToPublic) {
        return PostItCommand.builder()
                .message("안녕하세요")
                .color(Color.PINK)
                .positionParam(PositionParam.builder().dx(0.3).dy(0.5).build())
                .visibleToPublic(visibleToPublic)
                .build();
    }

    private void attach(final UUID doorOwnerId) {
        registerPostItUseCase.register(authorId, doorOwnerId, command(true));
    }

    private PostItAttachEligibility eligibility(final UUID doorOwnerId) {
        return postItAttachQuotaFacade.checkEligibility(authorId, doorOwnerId);
    }

    private String paymentId() {
        return "mock_" + UUID.randomUUID();
    }

    @Test
    @DisplayName("무료 1회 -> 두 번째는 postIt-010 -> 구매 -> 200 -> 산 만큼만 쓰고 다시 막힌다. 매 단계 사전 확인과 판정이 같다")
    void freeThenQuotaExceededThenPurchaseUnblocksOnce() {
        assertThat(eligibility(ownerId)).isEqualTo(new PostItAttachEligibility(true, false, 1, 0));
        attach(ownerId);

        assertThat(eligibility(ownerId)).isEqualTo(new PostItAttachEligibility(false, false, 0, 0));
        assertThatThrownBy(() -> attach(ownerId)).isInstanceOf(PostItDailyQuotaExceededException.class);

        assertThat(postItAttachQuotaFacade
                        .purchaseExtraAttach(authorId, ownerId, paymentId())
                        .granted())
                .isTrue();

        assertThat(eligibility(ownerId)).isEqualTo(new PostItAttachEligibility(true, false, 0, 1));
        attach(ownerId);

        assertThat(eligibility(ownerId)).isEqualTo(new PostItAttachEligibility(false, false, 0, 0));
        assertThatThrownBy(() -> attach(ownerId)).isInstanceOf(PostItDailyQuotaExceededException.class);
    }

    @Test
    @DisplayName("인연이면 한도가 없고, 무료·크레딧 기록도 남기지 않는다")
    void inyeonIsExempt() {
        given(relationLoader.existsAcceptedBetween(authorId, ownerId)).willReturn(true);

        attach(ownerId);
        attach(ownerId);
        attach(ownerId);

        assertThat(eligibility(ownerId).canAttach()).isTrue();
        assertThat(eligibility(ownerId).inyeon()).isTrue();
        assertThat(eligibility(ownerId).freeRemainingToday()).isEqualTo(1);
        assertThat(postItAttachCreditRepository.existsByAuthorIdAndDoorOwnerIdAndFreeAttachedOn(
                        authorId, ownerId, LocalDate.now(PostItAttachCredit.QUOTA_ZONE)))
                .isFalse();
    }

    @Test
    @DisplayName("무료는 문 주인마다 따로다 — 한 문에서 다 써도 다른 문에는 무료로 남긴다")
    void freeIsPerDoorOwner() {
        final UUID anotherOwnerId = saveDoorOwner("다른문주인");

        attach(ownerId);

        assertThat(eligibility(anotherOwnerId).freeRemainingToday()).isEqualTo(1);
        attach(anotherOwnerId);
    }

    @Test
    @DisplayName("크레딧은 산 문에만 쓴다 — 다른 문의 한도는 풀지 않는다")
    void creditIsBoundToDoor() {
        final UUID anotherOwnerId = saveDoorOwner("다른문주인");
        attach(anotherOwnerId);
        postItAttachQuotaFacade.purchaseExtraAttach(authorId, ownerId, paymentId());

        assertThat(eligibility(anotherOwnerId).canAttach()).isFalse();
        assertThatThrownBy(() -> attach(anotherOwnerId)).isInstanceOf(PostItDailyQuotaExceededException.class);
        assertThat(postItAttachQuotaFacade.checkEligibility(authorId, ownerId).paidCreditsRemaining())
                .isEqualTo(1);
    }

    @Test
    @DisplayName("무료가 남아 있으면 크레딧을 쓰지 않는다 — 무료가 먼저다")
    void freeIsUsedBeforeCredit() {
        postItAttachQuotaFacade.purchaseExtraAttach(authorId, ownerId, paymentId());

        attach(ownerId);

        assertThat(eligibility(ownerId)).isEqualTo(new PostItAttachEligibility(true, false, 0, 1));
    }

    @Test
    @DisplayName("무료는 KST 날짜로 센다 — 어제 쓴 무료는 오늘 한도에 영향이 없다")
    void yesterdaysFreeDoesNotCountToday() {
        final Users author = userRepository.getReferenceById(authorId);
        final Users owner = userRepository.getReferenceById(ownerId);
        final LocalDate yesterday = LocalDate.now(PostItAttachCredit.QUOTA_ZONE).minusDays(1);
        postItAttachCreditRepository.save(PostItAttachCredit.builder()
                .author(author)
                .doorOwner(owner)
                .freeAttachedOn(yesterday)
                .consumedAt(yesterday.atStartOfDay())
                .build());

        assertThat(eligibility(ownerId).freeRemainingToday()).isEqualTo(1);
        attach(ownerId);
    }

    @Test
    @DisplayName("같은 저장의 공개 범위 검증(postIt-005)이 막히면 쓴 무료도 되돌아간다")
    void freeIsRolledBackWhenOwnerOnlyCheckFails() {
        assertThatThrownBy(() -> registerPostItUseCase.register(authorId, ownerId, command(false)))
                .isInstanceOf(OwnerOnlyVisibilityNotAllowedException.class);

        assertThat(eligibility(ownerId).freeRemainingToday()).isEqualTo(1);
        attach(ownerId);
    }

    @Test
    @DisplayName("포스트잇을 지워도 쓴 무료는 돌아오지 않는다")
    void deletingPostItDoesNotRestoreFree() {
        attach(ownerId);

        postItRepository.deleteAll();

        assertThat(eligibility(ownerId).canAttach()).isFalse();
        assertThatThrownBy(() -> attach(ownerId)).isInstanceOf(PostItDailyQuotaExceededException.class);
    }

    @Test
    @DisplayName("같은 결제 식별자는 한 번만 적립하고, 다른 문에 쓰려 하면 postIt-009 로 거절한다")
    void paymentIdIsIdempotentAndBoundToDoor() {
        final UUID anotherOwnerId = saveDoorOwner("다른문주인");
        final String paymentId = paymentId();

        assertThat(postItAttachQuotaFacade
                        .purchaseExtraAttach(authorId, ownerId, paymentId)
                        .granted())
                .isTrue();
        assertThat(postItAttachQuotaFacade.purchaseExtraAttach(authorId, ownerId, paymentId))
                .satisfies(retry -> {
                    assertThat(retry.granted()).isFalse();
                    assertThat(retry.paidCreditsRemaining()).isEqualTo(1);
                });

        assertThatThrownBy(() -> postItAttachQuotaFacade.purchaseExtraAttach(authorId, anotherOwnerId, paymentId))
                .isInstanceOf(PostItPaymentAlreadyUsedException.class);
        assertThat(postItAttachQuotaFacade
                        .checkEligibility(authorId, anotherOwnerId)
                        .paidCreditsRemaining())
                .isZero();
    }
}
