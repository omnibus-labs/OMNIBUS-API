package umonaz.omnibus.interior.rdb.command.param;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.command.param.Field.PositionField;

@Builder
public record PropParam(
        Double width,
        Double aspectRatio,
        PositionField positionParam,
        Map<String, Object> uiProperties,
        Integer layerOrder,
        VariantParam variantParam) {

    public PropParam {
        if (Objects.isNull(uiProperties)) {
            uiProperties = Collections.emptyMap();
        }
        if (Objects.isNull(positionParam)) {
            positionParam = PositionField.initialize();
        }
        if (Objects.isNull(width)) {
            width = 0.0;
        }
        if (Objects.isNull(aspectRatio)) {
            aspectRatio = 0.0;
        }
        if (Objects.isNull(layerOrder)) {
            layerOrder = 0;
        }
    }
}
