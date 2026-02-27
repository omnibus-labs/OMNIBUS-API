package umonaz.omnibus.api.door.request.decoration.nested;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import umonaz.omnibus.decoration.domain.command.field.PositionField;

@Builder
public record PositionRequest(
    @JsonProperty("x")
    Double dx,

    @JsonProperty("y")
    Double dy
) {

    public PositionField toField() {
        return PositionField.builder()
                            .dx(dx)
                            .dy(dy)
                            .build();
    }
} 
