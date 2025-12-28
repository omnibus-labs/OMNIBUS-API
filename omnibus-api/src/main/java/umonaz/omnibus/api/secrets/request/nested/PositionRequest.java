package umonaz.omnibus.api.secrets.request.nested;

import lombok.Builder;
import umonaz.omnibus.secrets.rdb.command.param.PositionParam;

@Builder
public record PositionRequest(

    Double dx,

    Double dy
) {

    public PositionParam toParam(){
        return PositionParam.builder()
                            .dx(dx)
                            .dy(dy)
                            .build();
    }
} 