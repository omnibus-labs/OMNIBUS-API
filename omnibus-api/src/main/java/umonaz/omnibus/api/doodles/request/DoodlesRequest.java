package umonaz.omnibus.api.doodles.request;

import static umonaz.omnibus.common.CrudGroup.*;

import java.util.List;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.doodle.domain.command.DoodleContentCommand;

@Builder
public record DoodlesRequest(

    @NotEmpty(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
        Create.class,
        Update.class
    })
    List<DoodleContentRequest> doodleLines
) {

    public DoodleContentCommand toCommand() {
        return DoodleContentCommand.builder()
                            .doodleLines(
                                doodleLines.stream()
                                           .map((doodleLine) -> doodleLine.toCommand())
                                           .toList()
                            )
                            .build();
    }
    
} 
