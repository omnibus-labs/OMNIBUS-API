package umonaz.omnibus.door.request.door;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import lombok.Builder;
import umonaz.omnibus.door.rdb.command.DoorCommand;
import umonaz.omnibus.door.request.door.nested.CurrentHandleRequest;
import umonaz.omnibus.door.request.door.nested.CurrentPaintRequest;
import umonaz.omnibus.door.request.door.nested.CurrentSignRequest;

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
                          .currentPaintParam(currentPaintRequest.toParam())
                          .currentHandleParam(currentHandleRequest.toParam())
                          .currentSignParam(
                            currentSignRequest.stream()
                                              .map(currentSign -> currentSign.toParam())
                                              .collect(Collectors.toSet())
                            )
                          .build();
    }

} 