package umonaz.omnibus.interior.request.nested;

import java.util.Map;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.command.param.WallParam;

import static umonaz.omnibus.global.group.CrudGroup.*;

@Builder
public record WallRequest(


    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double aspectRatio,

    @JsonProperty("gradient")
    GradientRequest gradientRequest,
    
    @JsonProperty("ui_properties")
    Map<String, Double> uiProperties
) {

    public WallParam toParam() {
        return WallParam.builder()
                        .aspectRatio(aspectRatio)
                        .gradientParam(gradientRequest.toParam())
                        .uiProperties(uiProperties)
                        .build();
    }

} 
