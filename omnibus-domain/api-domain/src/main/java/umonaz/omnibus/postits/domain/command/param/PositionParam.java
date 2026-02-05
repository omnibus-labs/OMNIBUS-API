package umonaz.omnibus.postits.domain.command.param;

import lombok.Builder;
import umonaz.omnibus.postits.domain.model.vo.Position;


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
