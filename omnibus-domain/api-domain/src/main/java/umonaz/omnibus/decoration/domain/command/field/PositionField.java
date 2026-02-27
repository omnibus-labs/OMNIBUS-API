package umonaz.omnibus.decoration.domain.command.field;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import umonaz.omnibus.decoration.domain.model.vo.Position;

@Builder
public record PositionField(
    @JsonProperty("x")
    Double dx,

    @JsonProperty("y")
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
