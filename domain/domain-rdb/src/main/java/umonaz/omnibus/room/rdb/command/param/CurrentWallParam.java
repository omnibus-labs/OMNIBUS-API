package umonaz.omnibus.room.rdb.command.param;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.room.rdb.core.vo.CurrentWallSetting;

@Builder
public record CurrentWallParam(String wallId, Map<String, Object> settings) {

    public static final String THEME_INDEX = "themeIndex";

    public static final int DEFAULT_THEME_INDEX = 0;

    public CurrentWallParam {
        if (Objects.isNull(settings)) {
            settings = Collections.emptyMap();
        }
    }

    public CurrentWallSetting toEntity(Wall wall) {
        return CurrentWallSetting.builder().settings(createSettings(wall)).build();
    }

    private Map<String, Object> createSettings(Wall wall) {
        return new HashMap<>() {
            {
                putAll(settings);

                put("aspectRatio", getOrNull(wall.getAspectRatio()));

                put(THEME_INDEX, themeIndexOf(wall));
            }
        };
    }

    private int themeIndexOf(final Wall wall) {
        final Double themeIndex = wall.getUiProperties().get(THEME_INDEX);
        return Objects.isNull(themeIndex) ? DEFAULT_THEME_INDEX : themeIndex.intValue();
    }

    private <T> T getOrNull(T obj) {
        return Objects.isNull(obj) ? null : obj;
    }
}
