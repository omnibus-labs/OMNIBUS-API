package umonaz.omnibus.interior.request.nested;

import java.util.Map;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.command.param.PropParam;

import static umonaz.omnibus.global.group.CrudGroup.*;

@Builder
public record PropRequest(
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double width,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double aspectRatio,

    @JsonProperty("position")
    PositionRequest positionRequest,

    @JsonProperty("ui_properties")
    Map<String, Object> uiProperties,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Integer layerOrder,

    @JsonProperty("variant")
    VariantRequest variantRequest
) {

    public PropParam toParam() {
        return PropParam.builder()
                        .width(width)
                        .aspectRatio(aspectRatio)
                        .positionParam(positionRequest.toField())
                        .uiProperties(uiProperties)
                        .layerOrder(layerOrder)
                        .variantParam(variantRequest.toParam())
                        .build();
    }

} 
