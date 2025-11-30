package umonaz.omnibus.interior.rdb.command.param.Field;

import lombok.Builder;
import umonaz.omnibus.interior.rdb.core.vo.Position;

@Builder
public record PositionField(
    Double dx,

    Double dy
) {

    public static PositionField initialize(){
        return PositionField.builder()
                              .dx(0.0)
                              .dy(0.0)
                              .build();
    }

    public Position toEntity(){
        return Position.builder()
                       .dx(dx)
                       .dy(dy)
                       .build();
    }
} 
