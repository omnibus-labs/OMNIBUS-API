package umonaz.omnibus.seed.step;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 버킷에서 지울 키를 묶는 규칙을 확인한다.
 *
 * <p>DeleteObjects 는 한 번에 1000 개까지만 받는다. 한 개를 넘겨도, 딱 1000 개를 넘겨도, 1000 개를 넘겨도 빠지는 키가 없어야 한다. 본서버에는
 * 이미지 46 장이 시드를 돌린 횟수만큼 쌓여 있어 실제로 여러 묶음이 나온다.
 */
@DisplayName("LegacyResourceSweeper — 삭제 묶음")
class LegacyResourceSweeperTest {

    @Test
    @DisplayName("1000 개 이하는 한 묶음이다")
    void partition_underTheLimit_makesASingleBatch() {
        assertThat(LegacyResourceSweeper.partition(keys(1))).hasSize(1);
        assertThat(LegacyResourceSweeper.partition(keys(1000))).hasSize(1);
    }

    @Test
    @DisplayName("1000 개를 넘으면 묶음을 나눈다")
    void partition_overTheLimit_splits() {
        assertThat(LegacyResourceSweeper.partition(keys(1001))).hasSize(2);
        assertThat(LegacyResourceSweeper.partition(keys(2500))).hasSize(3);
    }

    @Test
    @DisplayName("묶어도 키가 빠지거나 겹치지 않는다")
    void partition_keepsEveryKeyExactlyOnce() {
        List<String> keys = keys(2500);

        assertThat(LegacyResourceSweeper.partition(keys).stream()
                        .flatMap(List::stream)
                        .toList())
                .containsExactlyElementsOf(keys);
    }

    @Test
    @DisplayName("지울 것이 없으면 묶음도 없다")
    void partition_empty_makesNoBatch() {
        assertThat(LegacyResourceSweeper.partition(List.of())).isEmpty();
    }

    private static List<String> keys(final int count) {
        return IntStream.range(0, count).mapToObj(index -> "key-" + index).toList();
    }
}
