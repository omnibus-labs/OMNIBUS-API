package umonaz.omnibus.door.eraser;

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
import umonaz.omnibus.ad.adapter.RewardedAdVerificationJpaLoader;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;
import umonaz.omnibus.ad.exception.RewardTransactionNotFoundException;
import umonaz.omnibus.ad.repository.RewardedAdVerificationRepository;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.decoration.service.DoorDecorationService;
import umonaz.omnibus.door.DoorService;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.constant.EraserSource;
import umonaz.omnibus.door.facade.DoorFacade;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.facade.UserFacade;
import umonaz.omnibus.users.repository.UserRepository;

/**
 * 광고로 받은 지우개 1회가 <b>실제로 한 번만</b> 쓰이는지 본다.
 *
 * <p>단위 테스트는 가드를 목으로 세우므로 「불렀다」까지만 본다. 여기서 보려는 것은 그 뒤다 — 소비 표시가
 * DB 에 남는가. 리워드 소비는 「잠그고 읽어 → 쓴 것으로 표시한다」가 한 트랜잭션 안에서 끝나야 하는데,
 * {@code DoorFacade} 는 무료 차감만 있던 동안 트랜잭션 경계가 없었다({@code DoorService.useFreeEraser} 가
 * 자기 것을 들고 있었다). 경계 없이 소비하면 <b>표시가 flush 되지 않아 같은 리워드를 몇 번이고 다시 쓸 수
 * 있다.</b> 이 테스트가 그 자리를 지킨다.
 *
 * <p>테스트 자신은 트랜잭션을 열지 않는다({@code NOT_SUPPORTED}). 바깥 트랜잭션을 쥐고 있으면 파사드의
 * 경계가 그 안으로 합쳐져 경계가 있든 없든 통과해 버린다. 실제 서비스에서도 요청 두 번은 트랜잭션 두 개다.
 */
@DataJpaTest(properties = {"spring.flyway.enabled=false", "omnibus.ad.ssv.required=true"})
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({DoorFacade.class, RewardedAdVerificationGuard.class, RewardedAdVerificationJpaLoader.class})
@DisplayName("광고로 받은 지우개 — 리워드 1건이 1회만 쓰인다")
class RewardedEraserIntegrationTest {

    @Autowired
    private DoorFacade doorFacade;

    @Autowired
    private RewardedAdVerificationRepository rewardedAdVerificationRepository;

    @Autowired
    private UserRepository userRepository;

    /** 문 꾸미기 카탈로그는 이 흐름과 무관하다. 문은 아래에서 직접 만들어 붙인다. */
    @MockitoBean
    private DoorDecorationService doorDecorationService;

    /** 인연 판정은 지우개와 무관하다. */
    @MockitoBean
    private RelationLoader relationLoader;

    /** 무료 차감 경로만 쓰는 협력자다. 광고 재원은 이쪽을 지나지 않는다. */
    @MockitoBean
    private DoorService doorService;

    /** 문 조회 경로만 쓰므로 로그인 사용자를 그대로 돌려주게 둔다. */
    @MockitoBean
    private UserFacade userFacade;

    private Users viewer;

    @BeforeEach
    void setUp() {
        rewardedAdVerificationRepository.deleteAll();

        final Door door = Door.builder().eraserCount(0).build();
        viewer = userRepository.save(Users.builder()
                .name("시청자")
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .userCode(UUID.randomUUID().toString().substring(0, 8))
                .door(door)
                .build());

        given(userFacade.findUser(viewer.getId().toString())).willReturn(viewer);
    }

    private void giveReward(final String transactionId) {
        rewardedAdVerificationRepository.save(RewardedAdVerification.builder()
                .transactionId(transactionId)
                .loginUser(viewer)
                .purchaseType(RewardPurchaseType.PAID_ERASER)
                .customData("{\"purchaseType\":\"PAID_ERASER\"}")
                .signatureVerified(Boolean.TRUE)
                .build());
    }

    @Test
    @DisplayName("리워드 1건으로 한 번 쓰면 소비 표시가 DB 에 남고, 두 번째는 AD-006 이다")
    void 리워드는_한_번만_쓰인다() {
        giveReward("ssv-eraser-1");

        assertThat(doorFacade.useEraser(viewer.getId().toString(), EraserSource.REWARDED))
                .isZero();

        assertThat(rewardedAdVerificationRepository
                        .findByTransactionId("ssv-eraser-1")
                        .orElseThrow()
                        .isConsumed())
                .isTrue();

        final String userId = viewer.getId().toString();
        assertThatThrownBy(() -> doorFacade.useEraser(userId, EraserSource.REWARDED))
                .isInstanceOf(RewardTransactionNotFoundException.class);
    }

    @Test
    @DisplayName("리워드가 없으면 지우개를 쓸 수 없다 — source 만 바꿔서는 열리지 않는다")
    void 리워드가_없으면_막힌다() {
        final String userId = viewer.getId().toString();

        assertThatThrownBy(() -> doorFacade.useEraser(userId, EraserSource.REWARDED))
                .isInstanceOf(RewardTransactionNotFoundException.class);
    }

    @Test
    @DisplayName("다른 기능의 리워드로는 지우개를 쓸 수 없다")
    void 다른_기능의_리워드로는_못_쓴다() {
        rewardedAdVerificationRepository.save(RewardedAdVerification.builder()
                .transactionId("ssv-knock-1")
                .loginUser(viewer)
                .purchaseType(RewardPurchaseType.KNOCK)
                .targetUserId(UUID.randomUUID())
                .signatureVerified(Boolean.TRUE)
                .build());

        final String userId = viewer.getId().toString();

        assertThatThrownBy(() -> doorFacade.useEraser(userId, EraserSource.REWARDED))
                .isInstanceOf(RewardTransactionNotFoundException.class);
    }
}
