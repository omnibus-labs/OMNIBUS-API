package umonaz.omnibus.interior.rdb.command;

import java.util.Map;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import umonaz.omnibus.door.rdb.service.command.GradientCommand;
import umonaz.omnibus.door.rdb.service.command.param.PositionParam;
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

     //wall
     @JsonProperty("wallAspectRatio")
     Double wallAspectRatio,
     
     @JsonProperty("gradient")
     GradientCommand wallGradientCommand,

     @JsonProperty("wallUiProperties")
     Map<String, Double> wallUiProperties,
     
     //floor
     Double floorAspectRatio,

     FloorType floorType,

     Map<String, Object> floorPattern,

     //signs
     Double propWidth,

     Double propAspectRatio,

     PositionParam propPositionParam,
    
     Map<String, Double> propUiProperties,

     Integer layerOrder
) {
} 