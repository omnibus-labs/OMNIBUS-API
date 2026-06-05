package umonaz.omnibus.doodle.domain.command;

import java.util.List;
import lombok.Builder;
import umonaz.omnibus.doodle.domain.command.param.DoodleContentParam;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;

@Builder
public record DoodleContentCommand(List<DoodleContentParam> doodleLines) {

    public Doodles toEntity() {
        return Doodles.builder()
                .doodleContents(DoodleContentParam.of(doodleLines))
                .build();
    }
}
