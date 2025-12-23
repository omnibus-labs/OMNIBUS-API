package umonaz.omnibus.api.interior.request;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import umonaz.omnibus.api.interior.request.nested.GradientRequest;
import umonaz.omnibus.api.interior.request.nested.PositionRequest;
import umonaz.omnibus.interior.rdb.command.InteriorPatchCommand;
import umonaz.omnibus.interior.rdb.core.constant.FloorType;

@Builder
public record InteriorPatchRequest(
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
     GradientRequest wallGradientRequest,

     @JsonProperty("wallUiProperties")
     Map<String, Double> wallUiProperties,
     
     //floor
     Double floorAspectRatio,

     FloorType floorType,

     Map<String, Object> floorPattern,

     //signs
     Double propWidth,

     Double propAspectRatio,

     PositionRequest propPositionRequest,
    
     Map<String, Double> propUiProperties,

     Integer layerOrder
) {

    public InteriorPatchCommand toCommand() {
        return InteriorPatchCommand.builder()
                                   .name(name)
                                   .isPaid(isPaid)
                                   .previewAssetsId(previewAssetsId)
                                   .price(price)
                                   .wallAspectRatio(wallAspectRatio)
                                   .wallGradientField(
                                       wallGradientRequest != null ? wallGradientRequest.toParam() : null
                                   )
                                   .wallUiProperties(wallUiProperties)
                                   .floorAspectRatio(floorAspectRatio)
                                   .floorType(floorType)
                                   .floorPattern(floorPattern)
                                   .propWidth(propWidth)
                                   .propAspectRatio(propAspectRatio)
                                   .propPositionParam(
                                       propPositionRequest != null ? propPositionRequest.toField() : null
                                   )
                                   .propUiProperties(propUiProperties)
                                   .layerOrder(layerOrder)
                                   .build();
    }
} 