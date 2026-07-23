package umonaz.omnibus.api.postit.request;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.constant.Color;

@Builder
public record PostItsRequest(
        @NotBlank(
                        message = "값이 빈 값입니다.",
                        groups = {Create.class, Update.class})
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                String message,
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                Color color,
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                PositionRequest positionRequest,
        List<HiddenRangeForPostItRequest> hiddenRanges,
        Boolean visibleToPublic) {

    public PostItsRequest {
        if (Objects.isNull(hiddenRanges)) {
            hiddenRanges = Collections.emptyList();
        }
        if (Objects.isNull(visibleToPublic)) {
            visibleToPublic = Boolean.TRUE;
        }
    }

    public PostItCommand toCommand() {
        return PostItCommand.builder()
                .message(message)
                .color(color)
                .positionParam(positionRequest.toField())
                .hiddenRangeParams(hiddenRanges.stream()
                        .map(HiddenRangeForPostItRequest::toParam)
                        .toList())
                .visibleToPublic(visibleToPublic)
                .build();
    }
}
