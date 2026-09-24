package umonaz.omnibus.postit.entitlement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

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
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.exception.OwnerOnlyVisibilityNotAllowedException;
import umonaz.omnibus.postit.exception.PostItPaymentAlreadyUsedException;
import umonaz.omnibus.postit.facade.OwnerOnlyEntitlementFacade;
import umonaz.omnibus.postit.quota.PostItAttachQuota;
import umonaz.omnibus.postit.repository.OwnerOnlyEntitlementRepository;
import umonaz.omnibus.postit.usecase.RegisterPostItUseCase;
import umonaz.omnibus.postit.validator.OwnerOnlyVisibilityValidator;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.adapter.UserJpaLoader;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.repository.UserRepository;

/**
 * 「문 주인에게만 공개」 유료 권한의 구매 -> 소비를 실제 DB 로 확인한다.
 *
 * <p>요청서의 완료 기준 그대로다 — 비인연이 권한 없이 owner-only 로 쓰면 postIt-005, 구매하면 같은 요청이
 * 통과, 그리고 그 저장으로 권한이 소진된다. 단위 테스트는 소비 포트를 목으로 세워 이 세 단계가 실제로 한 줄로
 * 이어지는지는 보지 못한다.
 *
 * <p>테스트 자신은 트랜잭션을 열지 않는다({@code NOT_SUPPORTED}). @DataJpaTest 기본값처럼 테스트가 바깥
 * 트랜잭션을 쥐고 있으면, 첫 단계에서 유즈케이스가 던진 예외가 그 트랜잭션을 rollback-only 로 표시해 뒤따르는
 * 구매·재저장이 통째로 실패한다. 실제 서비스에서도 요청 세 번은 트랜잭션 세 개다.
 *
 * <p>일일 작성 한도({@code omnibus.postit.attach-quota.enforce})는 끈다. 같은 사람이 같은 문에 여러 번 쓰는 시나리오라
 * 켜 두면 두 번째 저장부터 postIt-010 이 postIt-005 보다 먼저 나와, 여기서 보려는 공개 범위 권한 흐름이 가려진다.
 * 한도는 {@code PostItAttachQuotaIntegrationTest} 가 따로 본다.
 */
@DataJpaTest(
        properties = {
            "spring.flyway.enabled=false",
            "omnibus.postit.owner-only.require-entitlement=true",
            "omnibus.postit.attach-quota.enforce=false"
        })
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({
    RegisterPostItUseCase.class,
    PostItAttachQuota.class,
    DoorActivityNotifier.class,
    OwnerOnlyVisibilityValidator.class,
    OwnerOnlyEntitlementFacade.class,
    CreditBasedOwnerOnlyEntitlement.class,
    PostItJpaSaver.class,
    UserJpaLoader.class
})
@DisplayName("「문 주인에게만 공개」 유료 권한 — 구매부터 소비까지")
class OwnerOnlyEntitlementIntegrationTest {

    @Autowired
    private RegisterPostItUseCase registerPostItUseCase;

    @Autowired
    private OwnerOnlyEntitlementFacade ownerOnlyEntitlementFacade;

    @Autowired
    private OwnerOnlyEntitlementRepository ownerOnlyEntitlementRepository;

    @Autowired
    private UserRepository userRepository;

    /** 인연 판정은 관계 도메인의 일이라 여기서는 「비인연」으로 고정한다. */
    @MockitoBean
    private RelationLoader relationLoader;

    /** 포스트잇 저장이 문 주인에게 푸시를 요청한다. 권한 흐름과 무관해 발행만 받아 둔다. */
    @MockitoBean
    private EventPublisher eventPublisher;

    /**
     * 광고 리워드 판정은 이 시나리오의 관심사가 아니다.
     *
     * <p>기본값인 {@code null} 반환이 「검증을 끈 환경에 쓸 리워드가 없다」와 같아, 요청 식별자가 그대로 멱등 키가
     * 된다. 리워드 소비 자체는 {@code RewardedAdVerificationGuardTest} 가 본다.
     */
    @MockitoBean
    private RewardedAdVerificationGuard rewardedAdVerificationGuard;

    private UUID authorId;
    private UUID ownerId;

    @BeforeEach
    void setUp() {
        ownerOnlyEntitlementRepository.deleteAll();

        authorId = userRepository.save(newUser("작성자")).getId();
        ownerId = userRepository
                .save(newUser("문주인").toBuilder().door(Door.builder().build()).build())
                .getId();

        given(relationLoader.existsAcceptedBetween(authorId, ownerId)).willReturn(false);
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

    private PostItCommand ownerOnlyCommand() {
        return command(false);
    }

    private PostItCommand command(final Boolean visibleToPublic) {
        return PostItCommand.builder()
                .message("문 주인만 보세요")
                .color(Color.PINK)
                .positionParam(PositionParam.builder().dx(0.3).dy(0.5).build())
                .visibleToPublic(visibleToPublic)
                .build();
    }

    private long remainingCredits() {
        return ownerOnlyEntitlementRepository.countByUserIdAndConsumedAtIsNull(authorId);
    }

    @Test
    @DisplayName("권한 없음 -> postIt-005, 구매 -> 저장 성공, 그 저장으로 권한이 소진된다")
    void purchaseUnblocksOwnerOnlyAndIsConsumedOnce() {
        assertThatThrownBy(() -> registerPostItUseCase.register(authorId, ownerId, ownerOnlyCommand()))
                .isInstanceOf(OwnerOnlyVisibilityNotAllowedException.class);

        assertThat(ownerOnlyEntitlementFacade
                        .purchase(authorId, "mock_20260906_0001")
                        .granted())
                .isTrue();
        assertThat(remainingCredits()).isEqualTo(1);

        PostIt saved = registerPostItUseCase.register(authorId, ownerId, ownerOnlyCommand());

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getVisibleToPublic()).isFalse();
        assertThat(remainingCredits()).isZero();

        // 1회 소비형이라 산 만큼만 쓴다. 두 번째 저장은 다시 막힌다.
        assertThatThrownBy(() -> registerPostItUseCase.register(authorId, ownerId, ownerOnlyCommand()))
                .isInstanceOf(OwnerOnlyVisibilityNotAllowedException.class);
    }

    @Test
    @DisplayName("유료 플랜 플래그 없이 구매 권한만으로 통과한다")
    void creditAloneIsEnoughWithoutPremiumFlag() {
        assertThat(userRepository.findById(authorId).orElseThrow().getPrimarySetting())
                .isNull();

        ownerOnlyEntitlementFacade.purchase(authorId, "mock_20260906_0002");

        assertThat(registerPostItUseCase
                        .register(authorId, ownerId, ownerOnlyCommand())
                        .getVisibleToPublic())
                .isFalse();
    }

    @Test
    @DisplayName("같은 결제 식별자로 두 번 요청해도 권한은 하나만 적립된다")
    void samePaymentIdGrantsOnlyOneCredit() {
        assertThat(ownerOnlyEntitlementFacade
                        .purchase(authorId, "mock_20260906_0003")
                        .granted())
                .isTrue();
        assertThat(ownerOnlyEntitlementFacade
                        .purchase(authorId, "mock_20260906_0003")
                        .granted())
                .isFalse();

        assertThat(remainingCredits()).isEqualTo(1);
    }

    @Test
    @DisplayName("다른 사용자가 이미 쓴 결제 식별자는 postIt-009 로 거절한다")
    void paymentIdOfAnotherUserIsRejected() {
        ownerOnlyEntitlementFacade.purchase(authorId, "mock_20260906_0004");

        assertThatThrownBy(() -> ownerOnlyEntitlementFacade.purchase(ownerId, "mock_20260906_0004"))
                .isInstanceOf(PostItPaymentAlreadyUsedException.class);

        assertThat(ownerOnlyEntitlementRepository.countByUserIdAndConsumedAtIsNull(ownerId))
                .isZero();
    }

    @Test
    @DisplayName("전체 공개 저장은 권한을 쓰지 않는다")
    void publicPostItDoesNotConsumeCredit() {
        ownerOnlyEntitlementFacade.purchase(authorId, "mock_20260906_0005");

        registerPostItUseCase.register(authorId, ownerId, command(true));

        assertThat(remainingCredits()).isEqualTo(1);
    }

    @Test
    @DisplayName("인연의 문에 쓸 때는 권한이 있어도 쓰지 않는다 — 인연은 무료다")
    void inyeonDoorDoesNotConsumeCredit() {
        given(relationLoader.existsAcceptedBetween(authorId, ownerId)).willReturn(true);
        ownerOnlyEntitlementFacade.purchase(authorId, "mock_20260906_0006");

        registerPostItUseCase.register(authorId, ownerId, ownerOnlyCommand());

        assertThat(remainingCredits()).isEqualTo(1);
    }
}
