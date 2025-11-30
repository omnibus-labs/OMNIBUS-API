package umonaz.omnibus.door.rdb.command;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import lombok.Builder;
import umonaz.omnibus.door.rdb.command.param.CurrentHandleParam;
import umonaz.omnibus.door.rdb.command.param.CurrentPaintParam;
import umonaz.omnibus.door.rdb.command.param.CurrentSignParam;

@Builder
public record DoorCommand(

    @JsonProperty("currentPaint")
    CurrentPaintParam currentPaintRequest,

    @JsonProperty("currentHandle")
    CurrentHandleParam currentHandleRequest,

    @JsonDeserialize(as = LinkedHashSet.class)
    @JsonProperty("currentSign")
    Set<CurrentSignParam> currentSignRequest
) {

    public static DoorCommand toDefault(String userId){
        return DoorCommand.builder()
                          .currentHandleRequest(CurrentHandleParam.toDefault())
                          .currentSignRequest(Arrays.asList(CurrentSignParam.toDefault()).stream().collect(Collectors.toSet()))
                          .currentPaintRequest(CurrentPaintParam.toDefault())
                          .build();
    }

    public boolean existsCurrentHandle(){
        return Objects.nonNull(currentHandleRequest) && Objects.nonNull(currentHandleRequest.handleId());
    }
    public boolean existsCurrentPaint(){
        return Objects.nonNull(currentPaintRequest) && Objects.nonNull(currentPaintRequest.paintId());
    }
    public boolean existsCurrentSignRequest(){
        return Objects.nonNull(currentSignRequest) && !currentSignRequest.stream().filter(currentSignRequest -> Objects.nonNull(currentSignRequest.signId())).toList().isEmpty();
    }

} 