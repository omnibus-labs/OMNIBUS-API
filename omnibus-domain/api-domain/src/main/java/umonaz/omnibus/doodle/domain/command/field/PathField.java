package umonaz.omnibus.doodle.domain.command.field;

import lombok.Builder;
import umonaz.omnibus.doodle.domain.model.vo.Path;

@Builder
public record PathField(
    Double dx,

    Double dy
) {

    public Path toEntity(){
        return Path.builder()
                    .dx(dx)
                    .dy(dy)
                    .build();
    }
} 
