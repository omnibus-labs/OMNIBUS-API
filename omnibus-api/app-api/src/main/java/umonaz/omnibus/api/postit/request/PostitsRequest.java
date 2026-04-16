package umonaz.omnibus.api.postit.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.postit.domain.command.PostitCommand;
import umonaz.omnibus.postit.domain.model.constant.Color;

import static umonaz.omnibus.common.CrudGroup.*;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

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
    Color color,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    PositionRequest positionRequest,

    List<HiddenRangeForPostitRequest> hiddenRanges
) {
    
    public PostitsRequest{
        if( Objects.isNull(hiddenRanges) ){
            hiddenRanges = Collections.emptyList();
        }
    }

    public PostitCommand toCommand() {
        return PostitCommand.builder()
                             .message(message)
                             .color(color)
                             .positionParam(positionRequest.toField())
                             .hiddenRangeParams(
                                hiddenRanges.stream()
                                            .map( HiddenRangeForPostitRequest::toParam )
                                            .toList()
                             )
                             .build();
    }
}
