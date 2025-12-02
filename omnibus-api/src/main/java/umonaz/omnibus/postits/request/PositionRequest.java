package umonaz.omnibus.postits.request;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.postits.rdb.command.param.PositionParam;

import static umonaz.omnibus.global.group.CrudGroup.*;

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
