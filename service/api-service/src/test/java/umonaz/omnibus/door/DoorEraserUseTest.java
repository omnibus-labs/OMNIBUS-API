package umonaz.omnibus.door;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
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
import umonaz.omnibus.decoration.service.DoorDecorationService;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.constant.EraserSource;
import umonaz.omnibus.door.exception.DoorErrorCode;
import umonaz.omnibus.door.exception.InsufficientFreeEraserException;
import umonaz.omnibus.door.facade.DoorFacade;
import umonaz.omnibus.door.port.out.DoorLoader;
import umonaz.omnibus.door.repository.DoorRepository;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.facade.UserFacade;

@ExtendWith(MockitoExtension.class)
@DisplayName("지우개 1회 사용 — 무료 잔량과 광고 리워드")
class DoorEraserUseTest {

    private UUID doorId;

    @BeforeEach
    void setUp() {
        doorId = UUID.randomUUID();
    }

    @Nested
    @DisplayName("DoorService — 차감 확정")
    class Confirm {

        @Mock
        private DoorRepository doorRepository;

        @Mock
        private DoorLoader doorLoader;

        @InjectMocks
        private DoorService doorService;

        @Test
        @DisplayName("차감에 성공하면 남은 잔량을 돌려준다")
        void 차감_성공시_잔량을_돌려준다() {
            given(doorRepository.decreaseEraserCount(doorId)).willReturn(1);
            given(doorRepository.findEraserCountById(doorId)).willReturn(Optional.of(2));

            assertThat(doorService.useFreeEraser(doorId)).isEqualTo(2);
        }

        @Test
        @DisplayName("갱신된 행이 없으면 잔량 부족(DOOR-004)으로 거절한다")
        void 잔량이_없으면_거절한다() {
            given(doorRepository.decreaseEraserCount(doorId)).willReturn(0);

            assertThatThrownBy(() -> doorService.useFreeEraser(doorId))
                    .isInstanceOf(InsufficientFreeEraserException.class)
                    .extracting(exception -> ((InsufficientFreeEraserException) exception).getErrorCode())
                    .isEqualTo(DoorErrorCode.DOOR_INSUFFICIENT_FREE_ERASER);
        }

        /**
         * 잔량 조회는 차감이 확정된 뒤에만 의미가 있다. 막힌 요청까지 읽으면 응답에 실을 수도 없는 값을 위해 조회가 한 번 더 나간다.
         */
        @Test
        @DisplayName("차감이 막히면 잔량을 다시 읽지 않는다")
        void 차감이_막히면_조회하지_않는다() {
            given(doorRepository.decreaseEraserCount(doorId)).willReturn(0);

            assertThatThrownBy(() -> doorService.useFreeEraser(doorId))
                    .isInstanceOf(InsufficientFreeEraserException.class);

            verify(doorRepository, never()).findEraserCountById(doorId);
        }
    }

    @Nested
    @DisplayName("DoorFacade — 차감 대상은 로그인 사용자 본인의 문")
    class Target {

        @Mock
        private DoorDecorationService doorDecorationService;

        @Mock
        private DoorService doorService;

        @Mock
        private UserFacade userFacade;

        @Mock
        private RelationLoader relationLoader;

        @Mock
        private RewardedAdVerificationGuard rewardedAdVerificationGuard;

        @InjectMocks
        private DoorFacade doorFacade;

        private UUID givenMyDoor(final int eraserCount) {
            UUID userId = UUID.randomUUID();
            given(userFacade.findUser(userId.toString()))
                    .willReturn(Users.builder()
                            .id(userId)
                            .door(Door.builder()
                                    .id(doorId)
                                    .eraserCount(eraserCount)
                                    .build())
                            .build());
            return userId;
        }

        @Test
        @DisplayName("로그인 사용자의 문에서 깎고 잔량을 그대로 돌려준다")
        void 본인_문에서_차감한다() {
            UUID userId = givenMyDoor(3);
            given(doorService.useFreeEraser(doorId)).willReturn(2);

            assertThat(doorFacade.useEraser(userId.toString(), EraserSource.FREE))
                    .isEqualTo(2);
        }

        @Test
        @DisplayName("광고 재원은 본인 몫의 리워드 1건을 쓴다 — 대상이 언제나 내 문이라 묶을 값이 없다")
        void 광고_재원은_리워드를_쓴다() {
            UUID userId = givenMyDoor(0);

            doorFacade.useEraser(userId.toString(), EraserSource.REWARDED);

            verify(rewardedAdVerificationGuard)
                    .validateAndConsume(eq(userId), eq(RewardPurchaseType.PAID_ERASER), isNull(), any());
        }

        /** 무료 잔량은 계정에 지급된 몫이다. 광고를 볼수록 그 잔량이 줄면 앱이 「남은 무료」를 읽을 수 없다. */
        @Test
        @DisplayName("광고 재원은 무료 잔량을 건드리지 않고 그대로 돌려준다")
        void 광고_재원은_무료_잔량을_건드리지_않는다() {
            UUID userId = givenMyDoor(2);

            assertThat(doorFacade.useEraser(userId.toString(), EraserSource.REWARDED))
                    .isEqualTo(2);

            verify(doorService, never()).useFreeEraser(any());
        }

        @Test
        @DisplayName("리워드가 없으면 지우개를 쓸 수 없다 — source 만 바꿔서는 열리지 않는다")
        void 리워드가_없으면_거절한다() {
            UUID userId = givenMyDoor(0);
            willThrow(new RewardTransactionNotFoundException())
                    .given(rewardedAdVerificationGuard)
                    .validateAndConsume(eq(userId), eq(RewardPurchaseType.PAID_ERASER), isNull(), any());

            assertThatThrownBy(() -> doorFacade.useEraser(userId.toString(), EraserSource.REWARDED))
                    .isInstanceOf(RewardTransactionNotFoundException.class);
        }
    }
}
