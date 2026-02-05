package umonaz.omnibus.api.postits.request;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.postits.domain.command.param.PositionParam;

@Builder
public record PositionRequest(

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double dx,

    
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double dy
) {

    public PositionParam toField() {
        return PositionParam.builder()
                            .dx(dx)
                            .dy(dy)
                            .build();
    }
} 
