package umonaz.omnibus.door.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.Valid;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Builder;
import umonaz.omnibus.door.domain.command.DoorCommand;

@Builder
public record DoorRequest(
        @Valid @JsonProperty("currentPaint") CurrentPaintRequest currentPaintRequest,
        @Valid @JsonProperty("currentHandle") CurrentHandleRequest currentHandleRequest,
        @Valid @JsonDeserialize(as = LinkedHashSet.class) @JsonProperty("currentSign")
                Set<CurrentSignRequest> currentSignRequest) {

    public DoorCommand toCommand() {
        return DoorCommand.builder()
                .currentPaintParam(Objects.isNull(currentPaintRequest) ? null : currentPaintRequest.toParam())
                .currentHandleParam(Objects.isNull(currentHandleRequest) ? null : currentHandleRequest.toParam())
                .currentSignParam(
                        Objects.isNull(currentSignRequest)
                                ? null
                                : currentSignRequest.stream()
                                        .map(CurrentSignRequest::toParam)
                                        .collect(Collectors.toCollection(LinkedHashSet::new)))
                .build();
    }
}
