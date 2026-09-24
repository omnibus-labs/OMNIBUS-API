package umonaz.omnibus.ad.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.projection.DoorAdAttachTarget;
import umonaz.omnibus.ad.policy.AdImageSelector;
import umonaz.omnibus.ad.policy.DoorAdPlacementPolicy;
import umonaz.omnibus.ad.port.out.AdImageLoader;
import umonaz.omnibus.ad.port.out.DoorAdLoader;
import umonaz.omnibus.ad.port.out.DoorAdSaver;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.port.out.PostItLoader;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

/**
 * 요청서의 부착 규칙을 그대로 못 박는다.
 *
 * <p>"미접속 36h · 활성 2장 → 3장 부착(총 5장)", "미접속 7일 · 활성 15장 → 부착 없음" 이 두 예시가 규칙의
 * 전부이고, 나머지는 그 사이의 경계다.
 */
@DisplayName("AttachDoorAdUseCase — 미접속 문에 밀린 전단지 붙이기")
class AttachDoorAdUseCaseTest {

    private static final int IDLE_HOURS = 12;

    private DoorAdLoader doorAdLoader;
    private DoorAdSaver doorAdSaver;
    private AdImageLoader adImageLoader;
    private PostItLoader postItLoader;
    private UserLoader userLoader;
    private AttachDoorAdUseCase useCase;

    private Door door;
    private Users doorOwner;
    private AdImage adImage;

    @BeforeEach
    void setUp() {
        doorAdLoader = mock(DoorAdLoader.class);
        doorAdSaver = mock(DoorAdSaver.class);
        adImageLoader = mock(AdImageLoader.class);
        postItLoader = mock(PostItLoader.class);
        userLoader = mock(UserLoader.class);

        useCase = new AttachDoorAdUseCase(
                doorAdLoader,
                doorAdSaver,
                adImageLoader,
                postItLoader,
                userLoader,
                new AdImageSelector(),
                new DoorAdPlacementPolicy(0.15, 1.3333, 0.18, 20),
                IDLE_HOURS,
                500);

        door = Door.builder().id(UUID.randomUUID()).build();
        doorOwner = Users.builder().id(UUID.randomUUID()).door(door).build();
        adImage = AdImage.builder().id(UUID.randomUUID()).weight(1).active(true).build();

        given(adImageLoader.loadActive()).willReturn(List.of(adImage));
        given(userLoader.loadByIds(anyList())).willReturn(List.of(doorOwner));
        given(doorAdLoader.loadActivePositionsByDoorIds(anyList())).willReturn(List.of());
        given(postItLoader.loadPositionsByDoorIds(anyList())).willReturn(List.of());
    }

    @Nested
    @DisplayName("붙일 장수 계산")
    class AttachCount {

        @Test
        @DisplayName("미접속 36시간 · 활성 2장 → 3장을 붙여 총 5장이 된다")
        void 미접속36시간_활성2장_3장부착() {
            LocalDateTime lastLogin = LocalDateTime.now().minusHours(36);
            givenTarget(lastLogin, 2, null);

            int attached = useCase.attachToIdleDoors();

            assertThat(attached).isEqualTo(3);
            assertThat(savedDoorAds()).hasSize(3);
        }

        @Test
        @DisplayName("미접속 7일 · 활성 15장 → 상한이라 한 장도 붙지 않는다")
        void 미접속7일_활성15장_부착없음() {
            givenTarget(LocalDateTime.now().minusDays(7), DoorAd.MAX_ACTIVE_PER_DOOR, null);

            assertThat(useCase.attachToIdleDoors()).isZero();
            verifyNoInteractions(doorAdSaver);
        }

        @Test
        @DisplayName("상한까지만 붙인다 — 미접속 7일(14주기)이어도 활성 13장이면 2장이다")
        void 상한까지만_부착() {
            givenTarget(LocalDateTime.now().minusDays(7), 13, null);

            assertThat(useCase.attachToIdleDoors()).isEqualTo(2);
        }

        @Test
        @DisplayName("이미 붙인 몫은 다시 세지 않는다 — 마지막 부착 이후 지난 주기만 붙는다")
        void 마지막부착이후_주기만() {
            LocalDateTime now = LocalDateTime.now();
            givenTarget(now.minusHours(36), 2, now.minusHours(24));

            assertThat(useCase.attachToIdleDoors()).isEqualTo(2);
        }

        @Test
        @DisplayName("12시간이 지나지 않았으면 아무것도 붙이지 않는다 — 배치를 자주 돌려도 늘지 않는다")
        void 주기_미달_부착없음() {
            LocalDateTime now = LocalDateTime.now();
            givenTarget(now.minusHours(36), 1, now.minusHours(3));

            assertThat(useCase.attachToIdleDoors()).isZero();
            verifyNoInteractions(doorAdSaver);
        }
    }

    @Nested
    @DisplayName("만들어진 전단지")
    class Created {

        @Test
        @DisplayName("부착 시각을 12시간 격자에 찍는다 — 배치가 늦게 돌아도 주기가 밀리지 않는다")
        void 부착시각_12시간격자() {
            LocalDateTime lastLogin = LocalDateTime.now().minusHours(40);
            givenTarget(lastLogin, 0, null);

            useCase.attachToIdleDoors();

            assertThat(savedDoorAds())
                    .extracting(DoorAd::getAttachedAt)
                    .containsExactly(lastLogin.plusHours(12), lastLogin.plusHours(24), lastLogin.plusHours(36));
        }

        @Test
        @DisplayName("문·문 주인·이미지·좌표를 채우고 붙어 있는 상태로 만든다")
        void 필수값_채움() {
            givenTarget(LocalDateTime.now().minusHours(13), 0, null);

            useCase.attachToIdleDoors();

            assertThat(savedDoorAds()).singleElement().satisfies(doorAd -> {
                assertThat(doorAd.getDoor()).isEqualTo(door);
                assertThat(doorAd.getDoorOwner()).isEqualTo(doorOwner);
                assertThat(doorAd.getAdImage()).isEqualTo(adImage);
                assertThat(doorAd.isActive()).isTrue();
                assertThat(doorAd.getPosition().getDx()).isBetween(0.0, 1.0);
                assertThat(doorAd.getPosition().getDy()).isBetween(0.0, 1.0);
                assertThat(doorAd.getDeletedBy()).isNull();
            });
        }

        @Test
        @DisplayName("한 번에 여러 장을 붙여도 서로 다른 자리에 놓는다")
        void 같은배치_좌표가_겹치지_않는다() {
            givenTarget(LocalDateTime.now().minusHours(60), 0, null);

            useCase.attachToIdleDoors();

            List<DoorAd> saved = savedDoorAds();
            assertThat(saved).hasSize(5);
            assertThat(saved)
                    .extracting(doorAd -> doorAd.getPosition().getDx() + ":"
                            + doorAd.getPosition().getDy())
                    .doesNotHaveDuplicates();
        }
    }

    @Nested
    @DisplayName("건너뛰는 경우")
    class Skipped {

        @Test
        @DisplayName("대상 문이 없으면 이미지도 읽지 않는다")
        void 대상없음() {
            given(doorAdLoader.loadAttachTargets(any(), anyInt(), anyInt())).willReturn(List.of());

            assertThat(useCase.attachToIdleDoors()).isZero();
            verifyNoInteractions(adImageLoader, doorAdSaver);
        }

        @Test
        @DisplayName("붙일 이미지가 하나도 없으면 그 회차를 건너뛴다 — 다음 실행에서 다시 본다")
        void 이미지없음() {
            givenTarget(LocalDateTime.now().minusHours(36), 0, null);
            given(adImageLoader.loadActive()).willReturn(List.of());

            assertThat(useCase.attachToIdleDoors()).isZero();
            verifyNoInteractions(doorAdSaver);
        }

        @Test
        @DisplayName("문 주인을 못 찾으면 그 문만 건너뛴다 — 나머지 문의 부착을 막지 않는다")
        void 문주인_못찾음() {
            givenTarget(LocalDateTime.now().minusHours(36), 0, null);
            given(userLoader.loadByIds(anyList())).willReturn(List.of());

            assertThat(useCase.attachToIdleDoors()).isZero();
            verifyNoInteractions(doorAdSaver);
        }
    }

    private void givenTarget(
            final LocalDateTime lastLoginAt, final long activeCount, final LocalDateTime lastAttachedAt) {
        given(doorAdLoader.loadAttachTargets(any(), anyInt(), anyInt()))
                .willReturn(List.of(new DoorAdAttachTarget(
                        door.getId(), doorOwner.getId(), lastLoginAt, activeCount, lastAttachedAt)));
    }

    @SuppressWarnings("unchecked")
    private List<DoorAd> savedDoorAds() {
        ArgumentCaptor<List<DoorAd>> captor = ArgumentCaptor.forClass(List.class);
        verify(doorAdSaver).executeAll(captor.capture());
        return captor.getValue();
    }
}
