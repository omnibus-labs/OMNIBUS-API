package umonaz.omnibus.interior.rdb.command.param;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.command.param.Field.GradientField;

@Builder
public record WallParam(
        Double aspectRatio,
        GradientField gradientParam,
        @JsonProperty("ui_properties") Map<String, Double> uiProperties) {

    public WallParam {
        if (Objects.isNull(uiProperties)) {
            uiProperties = Collections.emptyMap();
        }
        if (Objects.isNull(gradientParam)) {
            gradientParam = GradientField.initialize();
        }
        if (Objects.isNull(aspectRatio)) {
            aspectRatio = 0.0;
        }
    }
}
