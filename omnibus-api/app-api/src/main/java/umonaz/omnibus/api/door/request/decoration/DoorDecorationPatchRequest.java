package umonaz.omnibus.api.door.request.decoration;

import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import umonaz.omnibus.api.door.request.decoration.nested.GradientRequest;
import umonaz.omnibus.api.door.request.decoration.nested.PositionRequest;
import umonaz.omnibus.api.door.request.decoration.nested.VariantRequest;
import umonaz.omnibus.decoration.domain.command.DoorDecorationPatchCommand;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record DoorDecorationPatchRequest(
    String name,

    Boolean isPaid,

    @ValidUUID
    String previewAssetsId,
    
    Integer price,
     /**
     * type에 따라 받는 값이 다름
     */

     //paint
     GradientRequest gradient,
     
     String handleColorName,

     Double paintAspectRatio,
     
     //handle
     @ValidUUID
     List<VariantRequest> handleVariants,

     PositionRequest handlePosition,

     Map<String, Double> size,

     @JsonProperty("ui_properties")
     Map<String, String> uiProperties,

     //signs
     @ValidUUID
     String signAssetsId,

     Double signWidth,

     PositionRequest signPosition,

     Double signAspectRatio
) {

    @JsonIgnore
    public DoorDecorationPatchCommand toCommand() {
        return DoorDecorationPatchCommand.builder()
                                         .name(name)
                                         .isPaid(isPaid)
                                         .previewAssetsId(previewAssetsId)
                                         .price(price)
                                         .gradient(gradient != null ? gradient.toCommand() : null)
                                         .handleColorName(handleColorName)
                                         .paintAspectRatio(paintAspectRatio)
                                         .handleVariants(
                                            handleVariants.stream()
                                                          .map(handleVariant -> handleVariant.toParam())
                                                          .toList()
                                         )
                                         .handlePosition(handlePosition.toField())
                                         .size(size)
                                         .uiProperties(uiProperties)
                                         .signAssetsId(signAssetsId)
                                         .signWidth(signWidth)
                                         .signPosition(signPosition.toField())
                                         .signAspectRatio(signAspectRatio)
                                         .build();
    }
} 
