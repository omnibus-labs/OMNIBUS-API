package umonaz.omnibus.secrets.rdb.command.param;

import lombok.Builder;
import umonaz.omnibus.door.rdb.core.vo.decoration.Position;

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

    public static PositionParam of(Position position){
        return PositionParam.builder()
                            .dx(position.getDx())
                            .dy(position.getDy())
                            .build();
    }
} 