package umonaz.omnibus.api.interior.request.nested;

import lombok.Builder;
import umonaz.omnibus.interior.rdb.command.param.Field.PositionField;

@Builder
public record PositionRequest(
    Double dx,

    Double dy
) {

    public PositionField toField() {
        return PositionField.builder()
                            .dx(dx)
                            .dy(dy)
                            .build();
    }
} 
