package umonaz.omnibus.interior.rdb.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.command.param.Field.GradientField;
import umonaz.omnibus.interior.rdb.command.param.Field.PositionField;
import umonaz.omnibus.interior.rdb.core.constant.FloorType;

@Builder
public record InteriorPatchCommand(
        String name,
        Boolean isPaid,
        String previewAssetsId,
        Integer price,
        /**
         * type에 따라 받는 값이 다름
         */

        // wall
        @JsonProperty("wallAspectRatio") Double wallAspectRatio,
        @JsonProperty("gradient") GradientField wallGradientField,
        @JsonProperty("wallUiProperties") Map<String, Double> wallUiProperties,

        // floor
        Double floorAspectRatio,
        FloorType floorType,
        Map<String, Object> floorPattern,

        // signs
        Double propWidth,
        Double propAspectRatio,
        PositionField propPositionParam,
        Map<String, Double> propUiProperties,
        Integer layerOrder) {}
