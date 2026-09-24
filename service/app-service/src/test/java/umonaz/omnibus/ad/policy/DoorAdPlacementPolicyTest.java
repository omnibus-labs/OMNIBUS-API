package umonaz.omnibus.ad.policy;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.ad.domain.model.vo.AdPosition;
import umonaz.omnibus.door.domain.projection.DoorPosition;

@DisplayName("DoorAdPlacementPolicy — 새 전단지 자리 고르기")
class DoorAdPlacementPolicyTest {

    private static final UUID DOOR_ID = UUID.randomUUID();

    /** 운영 기본값과 같은 설정. 전단지는 문 너비의 15%, 세로는 그 4/3. */
    private final DoorAdPlacementPolicy policy = new DoorAdPlacementPolicy(0.15, 1.3333, 0.18, 20);

    @Nested
    @DisplayName("좌표 범위")
    class Bounds {

        @Test
        @DisplayName("전단지가 문 밖으로 걸치지 않는다 — 좌표에 전단지 크기를 더해도 1.0 을 넘지 않는다")
        void 문안쪽으로_clamp() {
            List<AdPosition> positions = IntStream.range(0, 500)
                    .mapToObj(index -> policy.nextPosition(List.of(), List.of()))
                    .toList();

            assertThat(positions).allSatisfy(position -> {
                assertThat(position.getDx()).isBetween(0.0, 1.0 - policy.flyerWidth());
                assertThat(position.getDy()).isBetween(0.0, 1.0 - policy.flyerHeight());
            });
        }

        @Test
        @DisplayName("전단지가 문보다 크게 설정되면 좌표를 0 으로 눌러 둔다 — 음수 범위를 만들지 않는다")
        void 전단지가_문보다_큰경우() {
            DoorAdPlacementPolicy oversized = new DoorAdPlacementPolicy(1.5, 1.0, 0.18, 20);

            AdPosition position = oversized.nextPosition(List.of(), List.of());

            assertThat(position.getDx()).isZero();
            assertThat(position.getDy()).isZero();
        }
    }

    @Nested
    @DisplayName("겹침 회피")
    class Overlap {

        @Test
        @DisplayName("이미 전단지가 덮은 띠를 피해 아래쪽에 놓는다")
        void 차있는쪽을_피한다() {
            // 문 위쪽에 전단지를 가로로 촘촘히 깐다. 전단지 높이가 0.2 라 dy 0.3 아래가 전부 막힌다.
            List<DoorPosition> occupied = strip(0.1);

            List<AdPosition> positions = IntStream.range(0, 200)
                    .mapToObj(index -> policy.nextPosition(occupied, List.of()))
                    .toList();

            assertThat(positions).allSatisfy(position -> assertThat(position.getDy())
                    .isGreaterThanOrEqualTo(0.1 + policy.flyerHeight()));
        }

        @Test
        @DisplayName("피할 자리가 없으면 그래도 자리를 준다 — 미접속인데 전단지가 늘지 않는 편이 더 나쁘다")
        void 빈자리없음_포기하지_않는다() {
            List<DoorPosition> everywhere = new ArrayList<>();
            for (double dx = 0.0; dx <= 1.0; dx += 0.02) {
                for (double dy = 0.0; dy <= 1.0; dy += 0.02) {
                    everywhere.add(new DoorPosition(DOOR_ID, dx, dy));
                }
            }

            AdPosition position = policy.nextPosition(everywhere, List.of());

            assertThat(position).isNotNull();
            assertThat(position.getDx()).isBetween(0.0, 1.0 - policy.flyerWidth());
        }

        @Test
        @DisplayName("포스트잇도 피한다 — 문 표면은 전단지와 포스트잇이 나눠 쓴다")
        void 포스트잇도_피한다() {
            // 포스트잇 한 장을 0.18 로 보므로 dy 0.28 아래가 막힌다.
            List<DoorPosition> postits = strip(0.1);

            List<AdPosition> positions = IntStream.range(0, 200)
                    .mapToObj(index -> policy.nextPosition(List.of(), postits))
                    .toList();

            assertThat(positions)
                    .allSatisfy(position -> assertThat(position.getDy()).isGreaterThanOrEqualTo(0.28));
        }
    }

    /** 문 위쪽을 가로로 덮는 띠. dx 는 전부 채우고 dy 는 0 부터 주어진 값까지다. */
    private static List<DoorPosition> strip(final double maxDy) {
        List<DoorPosition> occupied = new ArrayList<>();
        for (double dx = 0.0; dx <= 0.9; dx += 0.05) {
            for (double dy = 0.0; dy <= maxDy; dy += 0.05) {
                occupied.add(new DoorPosition(DOOR_ID, dx, dy));
            }
        }
        return occupied;
    }

    @Test
    @DisplayName("plus — 방금 고른 자리를 회피 목록에 더한다. 한 배치에서 여러 장이 같은 자리에 겹치지 않게")
    void plus_회피목록에_추가() {
        List<DoorPosition> occupied = List.of();

        List<DoorPosition> next = policy.plus(occupied, DOOR_ID, AdPosition.of(0.2, 0.3));

        assertThat(occupied).isEmpty();
        assertThat(next).containsExactly(new DoorPosition(DOOR_ID, 0.2, 0.3));
    }
}
