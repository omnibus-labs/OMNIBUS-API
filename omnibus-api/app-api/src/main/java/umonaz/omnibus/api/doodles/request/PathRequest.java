package umonaz.omnibus.api.doodles.request;

import umonaz.omnibus.doodle.domain.command.field.PathField;

public record PathRequest(
    Double dx,

    Double dy
) {

    public PathField toField(){
        return PathField.builder()
                        .dx(dx)
                        .dy(dy)
                        .build();
    }
} 
