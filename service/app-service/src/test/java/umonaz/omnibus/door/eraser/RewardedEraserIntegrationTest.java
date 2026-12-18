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

    @MockitoBean
    private DoorDecorationService doorDecorationService;

    @MockitoBean
    private RelationLoader relationLoader;

    @MockitoBean
    private DoorService doorService;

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
