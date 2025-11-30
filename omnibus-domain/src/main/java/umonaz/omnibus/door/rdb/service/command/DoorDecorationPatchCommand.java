package umonaz.omnibus.door.rdb.service.command;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import umonaz.omnibus.door.rdb.service.command.param.PositionParam;
import umonaz.omnibus.door.rdb.service.command.param.VariantParam;
import umonaz.omnibus.global.annotation.VDUD;

@Builder
public record DoorDecorationPatchCommand(
    String name,

    Boolean isPaid,

    @VDUD
    String previewAssetsId,
    
    Integer price,
     /**
     * type에 따라 받는 값이 다름
     */

     //paint
     GradientCommand gradient,
     
     String handleColorName,

     Double paintAspectRatio,
     
     //handle
     @VDUD
     List<VariantParam> handleVariants,

     PositionParam handlePosition,

     Map<String, Double> size,

     @JsonProperty("ui_properties")
     Map<String, String> uiProperties,

     //signs
     @VDUD
     String signAssetsId,

     Double signWidth,

     PositionParam signPosition,

     Double signAspectRatio
) {

    @JsonIgnore
    public boolean isAssetPresent(){
        return Objects.nonNull(previewAssetsId);
    }

    @JsonIgnore
    public boolean isVariantPresent(){
        return Objects.nonNull(handleVariants) && !handleVariants.isEmpty();
    }

    @JsonIgnore
    public boolean isSignAssetPresent(){
        return Objects.nonNull(signAssetsId);
    }
} 
