package umonaz.omnibus.room.rdb.command.param;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.interior.rdb.core.constant.FloorType;
import umonaz.omnibus.interior.rdb.entity.Floor;

/**
 * 방에 저장하는 바닥 설정이 고른 바닥과 어긋나지 않는지 확인한다.
 *
 * <p>무늬 종류는 이 값으로 정하고 색은 벽 테마를 따른다. 둘 다 방 설정에 있어야 앱이 카탈로그 없이 바닥을 그린다.
 */
@DisplayName("CurrentFloorParam")
class CurrentFloorParamTest {

    private Floor floor(final Object floorPatternIndex) {
        return Floor.builder()
                .id(UUID.randomUUID())
                .name("줄무늬")
                .floorType(FloorType.STRIPE)
                .aspectRatio(1.0)
                .pattern(floorPatternIndex == null ? Map.of() : Map.of("floorPatternIndex", floorPatternIndex))
                .build();
    }

    @Test
    @DisplayName("카탈로그의 무늬 인덱스와 무늬 종류를 함께 싣는다")
    void carriesCatalogPattern() {
        Map<String, Object> settings = CurrentFloorParam.builder()
                .floorId("floor")
                .build()
                .toEntity(floor(2))
                .getSettings();

        assertThat(settings)
                .containsEntry("floorPatternIndex", 2)
                .containsEntry("floorType", FloorType.STRIPE)
                .containsEntry("name", "줄무늬");
    }

    @Test
    @DisplayName("클라이언트가 보낸 무늬 인덱스는 카탈로그 값으로 덮는다")
    void catalogOverridesClientPatternIndex() {
        Map<String, Object> settings = CurrentFloorParam.builder()
                .floorId("floor")
                .settings(Map.of("floorPatternIndex", 0))
                .build()
                .toEntity(floor(2))
                .getSettings();

        assertThat(settings).containsEntry("floorPatternIndex", 2);
    }

    @Test
    @DisplayName("무늬가 적히지 않은 바닥은 0 으로 둔다")
    void fallsBackToNoPattern() {
        Map<String, Object> settings = CurrentFloorParam.builder()
                .floorId("floor")
                .build()
                .toEntity(floor(null))
                .getSettings();

        assertThat(settings).containsEntry("floorPatternIndex", 0);
    }
}
