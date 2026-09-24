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

    /** 바닥 무늬 인덱스 키. 카탈로그의 {@code pattern} 과 방 설정이 같은 이름을 쓴다. */
    public static final String FLOOR_PATTERN_INDEX = "floorPatternIndex";

    /** 무늬를 적어 두지 않은 바닥의 무늬 인덱스. 「무늬 없음」과 같은 값이다. */
    public static final int DEFAULT_FLOOR_PATTERN_INDEX = 0;

    public CurrentFloorParam {
        if (Objects.isNull(settings)) {
            settings = Collections.emptyMap();
        }
    }

    public CurrentFloorSetting toEntity(Floor floor) {
        return CurrentFloorSetting.builder().settings(createSettings(floor)).build();
    }

    /**
     * 카탈로그가 정한 값을 클라이언트가 보낸 값 위에 덮는다. 이유는 {@link CurrentWallParam#createSettings} 와 같다.
     *
     * <p>무늬 인덱스를 함께 적어 두면 앱이 카탈로그를 다시 받지 않고도 무늬 종류를 정한다. 색은 벽 테마를 따르므로
     * {@code currentWall.settings.themeIndex} 와 짝을 이룬다.
     */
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

    /** 카탈로그의 무늬 인덱스. JSON 에서 읽어 온 값이라 정수 계열이면 무엇이든 정수로 맞춘다. */
    private int floorPatternIndexOf(final Floor floor) {
        final Object floorPatternIndex = floor.getPattern().get(FLOOR_PATTERN_INDEX);
        return (floorPatternIndex instanceof Number number) ? number.intValue() : DEFAULT_FLOOR_PATTERN_INDEX;
    }

    private <T> T getOrNull(T obj) {
        return Objects.isNull(obj) ? null : obj;
    }
}
