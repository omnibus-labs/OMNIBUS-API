package umonaz.omnibus.api.door.request.door;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import lombok.Builder;
import umonaz.omnibus.api.door.request.door.nested.CurrentHandleRequest;
import umonaz.omnibus.api.door.request.door.nested.CurrentPaintRequest;
import umonaz.omnibus.api.door.request.door.nested.CurrentSignRequest;
import umonaz.omnibus.door.domain.command.DoorCommand;

@Builder
public record DoorRequest(

    @JsonProperty("currentPaint")
    CurrentPaintRequest currentPaintRequest,

    @JsonProperty("currentHandle")
    CurrentHandleRequest currentHandleRequest,

    @JsonDeserialize(as = LinkedHashSet.class)
    @JsonProperty("currentSign")
    Set<CurrentSignRequest> currentSignRequest
) {

    public DoorCommand toCommand() {
        return DoorCommand.builder()
                          .currentPaintParam(Objects.isNull(currentPaintRequest)? null: currentPaintRequest.toParam())
                          .currentHandleParam(Objects.isNull(currentHandleRequest)? null: currentHandleRequest.toParam())
                          .currentSignParam(
                                    Objects.isNull(currentSignRequest) || currentSignRequest.isEmpty()?
                                    Collections.emptySet():
                                    currentSignRequest.stream()
                                            .map(CurrentSignRequest::toParam)
                                            .collect(Collectors.toSet())
                            )
                          .build();
    }

} 