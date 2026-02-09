package umonaz.omnibus.postit.domain.command.param;

import lombok.Builder;
import umonaz.omnibus.postit.domain.model.vo.Position;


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
