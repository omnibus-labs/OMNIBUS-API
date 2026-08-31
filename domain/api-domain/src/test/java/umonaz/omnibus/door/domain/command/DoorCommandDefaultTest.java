package umonaz.omnibus.door.domain.command;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("DoorCommand.toDefault — 문 생성 기본 꾸미기")
class DoorCommandDefaultTest {

    /** 시드가 door_decoration 행의 기본키를 만드는 방식과 같다. (SeedId.of) */
    private static UUID seedId(final String key) {
        return UUID.nameUUIDFromBytes(("door_decoration:" + key).getBytes(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("손잡이·페인트 id 를 실어 patchDoor 분기에 들어간다")
    void toDefault_손잡이와_페인트_id_를_싣는다() {
        DoorCommand command = DoorCommand.toDefault();

        assertThat(command.existsCurrentHandle()).isTrue();
        assertThat(command.existsCurrentPaint()).isTrue();
    }

    @Test
    @DisplayName("기본 손잡이는 시드 카탈로그의 「클래식 손잡이」다")
    void toDefault_기본_손잡이는_클래식_손잡이다() {
        assertThat(DoorCommand.toDefault().currentHandleParam().handleId())
                .isEqualTo(seedId("클래식_손잡이").toString());
    }

    @Test
    @DisplayName("기본 페인트는 시드 카탈로그의 「퍼플 도어」다")
    void toDefault_기본_페인트는_퍼플_도어다() {
        assertThat(DoorCommand.toDefault().currentPaintParam().paintId())
                .isEqualTo(seedId("퍼플_도어").toString());
    }

    @Test
    @DisplayName("표찰은 기본으로 붙이지 않는다")
    void toDefault_표찰은_붙이지_않는다() {
        assertThat(DoorCommand.toDefault().existsCurrentSignRequest()).isFalse();
    }
}
