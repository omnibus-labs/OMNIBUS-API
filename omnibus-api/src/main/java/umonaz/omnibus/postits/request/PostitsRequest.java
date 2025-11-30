package umonaz.omnibus.postits.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.postits.rdb.command.PostitsCommand;

import java.util.List;
import java.util.Map;
import static umonaz.omnibus.global.group.CrudGroup.*;

@Builder
public record PostitsRequest(

    @NotBlank(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String message,

    @NotBlank(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String color,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    PositionRequest positionRequest,

    List<Map<String, Object>> hiddenRanges
) {
    
    public PostitsCommand toCommand() {
        return PostitsCommand.builder()
                             .message(message)
                             .color(color)
                             .positionParam(positionRequest.toField())
                             .hiddenRanges(hiddenRanges)
                             .build();
    }
}
