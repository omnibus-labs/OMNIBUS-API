package umonaz.omnibus.door.rdb.service.command.param;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import umonaz.omnibus.door.rdb.core.vo.decoration.Position;

@Builder
public record PositionParam(
    @JsonProperty("x")
    Double dx,

    @JsonProperty("y")
    Double dy
) {

    public static PositionParam initialize(){
        return PositionParam.builder()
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
