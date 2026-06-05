package umonaz.omnibus.door.domain.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Builder;
import umonaz.omnibus.door.domain.command.param.CurrentHandleParam;
import umonaz.omnibus.door.domain.command.param.CurrentPaintParam;
import umonaz.omnibus.door.domain.command.param.CurrentSignParam;

@Builder
public record DoorCommand(
        @JsonProperty("currentPaint") CurrentPaintParam currentPaintParam,
        @JsonProperty("currentHandle") CurrentHandleParam currentHandleParam,
        @JsonDeserialize(as = LinkedHashSet.class) @JsonProperty("currentSign")
                Set<CurrentSignParam> currentSignParam) {

    public static DoorCommand toDefault() {
        return DoorCommand.builder()
                .currentHandleParam(CurrentHandleParam.toDefault())
                .currentSignParam(
                        Arrays.asList(CurrentSignParam.toDefault()).stream().collect(Collectors.toSet()))
                .currentPaintParam(CurrentPaintParam.toDefault())
                .build();
    }

    public boolean existsCurrentHandle() {
        return Objects.nonNull(currentHandleParam) && Objects.nonNull(currentHandleParam.handleId());
    }

    public boolean existsCurrentPaint() {
        return Objects.nonNull(currentPaintParam) && Objects.nonNull(currentPaintParam.paintId());
    }

    public boolean existsCurrentSignRequest() {
        return Objects.nonNull(currentSignParam)
                && !currentSignParam.stream()
                        .filter(currentSignRequest -> Objects.nonNull(currentSignRequest.signId()))
                        .toList()
                        .isEmpty();
    }
}
