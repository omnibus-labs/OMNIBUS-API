package umonaz.omnibus.room.rdb.command.param;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.room.rdb.core.vo.CurrentFloorSetting;

@Builder
public record CurrentFloorParam(String floorId, Map<String, Object> settings) {

    public static final String FLOOR_PATTERN_INDEX = "floorPatternIndex";

    public static final int DEFAULT_FLOOR_PATTERN_INDEX = 0;

    public CurrentFloorParam {
        if (Objects.isNull(settings)) {
            settings = Collections.emptyMap();
        }
    }

    public CurrentFloorSetting toEntity(Floor floor) {
        return CurrentFloorSetting.builder().settings(createSettings(floor)).build();
    }

    private Map<String, Object> createSettings(Floor floor) {
        return new HashMap<>() {
            {
                putAll(settings);

                put("name", getOrNull(floor.getName()));

                put("floorType", getOrNull(floor.getFloorType()));

                put("aspectRatio", getOrNull(floor.getAspectRatio()));

                put(FLOOR_PATTERN_INDEX, floorPatternIndexOf(floor));
            }
        };
    }

    private int floorPatternIndexOf(final Floor floor) {
        final Object floorPatternIndex = floor.getPattern().get(FLOOR_PATTERN_INDEX);
        return (floorPatternIndex instanceof Number number) ? number.intValue() : DEFAULT_FLOOR_PATTERN_INDEX;
    }

    private <T> T getOrNull(T obj) {
        return Objects.isNull(obj) ? null : obj;
    }
}
