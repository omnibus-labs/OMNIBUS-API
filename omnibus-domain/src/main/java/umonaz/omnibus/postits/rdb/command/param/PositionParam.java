package umonaz.omnibus.postits.rdb.command.param;

import lombok.Builder;
import umonaz.omnibus.postits.rdb.core.vo.Position;


@Builder
public record PositionParam(

    Double dx,

    Double dy
) {

    public Position toEntity(){
        return Position.builder()
                       .dx(dx)
                       .dy(dy)
                       .build();
    }
} 
