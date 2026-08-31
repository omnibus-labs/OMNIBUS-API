package umonaz.omnibus.door.domain.command.param;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.door.domain.model.vo.CurrentPaintSetting;

@Builder
public record CurrentPaintParam(String paintId, Map<String, Object> settings) {

    /**
     * 문을 새로 만들 때 칠하는 페인트. 시드 카탈로그의 「퍼플 도어」다.
     *
     * <p>손잡이와 같은 방식으로 시드 이름에서 유도한 기본키다({@code
     * UUID.nameUUIDFromBytes("door_decoration:퍼플_도어")}).
     *
     * <p>손잡이 이미지는 페인트의 {@code handleColorName} 에 맞는 variant 로 고르므로, 손잡이만 채우고 페인트를 비워 두면
     * 기본 손잡이 이미지와 문 색이 어긋난다. 둘은 함께 채운다.
     */
    private static final String DEFAULT_PAINT_ID = "0d552a5b-1c00-396f-8e98-6ee20d7f6c61";

    public CurrentPaintParam {
        if (Objects.isNull(settings)) {
            settings = Collections.emptyMap();
        }
    }

    public static CurrentPaintParam toDefault() {
        return CurrentPaintParam.builder().paintId(DEFAULT_PAINT_ID).build();
    }

    public CurrentPaintSetting toEntity(Paint paint) {
        return CurrentPaintSetting.builder().settings(createSettings(paint)).build();
    }

    private Map<String, Object> createSettings(Paint paint) {

        return new HashMap<>() {
            {
                put("handleColorName", Objects.isNull(paint.getHandleColorName()) ? null : paint.getHandleColorName());

                put("aspectRatio", Objects.isNull(paint.getPaintAspectRatio()) ? null : paint.getPaintAspectRatio());

                putAll(settings);
            }
        };
    }
}
