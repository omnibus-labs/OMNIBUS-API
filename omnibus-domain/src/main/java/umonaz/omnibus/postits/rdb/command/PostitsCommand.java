package umonaz.omnibus.postits.rdb.command;

import lombok.Builder;
import umonaz.omnibus.postits.rdb.command.param.PositionParam;
import umonaz.omnibus.postits.rdb.entity.Postits;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Builder
public record PostitsCommand(

    String message,

    String color,

    PositionParam positionRequest,

    List<Map<String, Object>> hiddenRanges
) {
    
    public Postits toEntity(){
        return Postits.builder()
                      .message(message)
                      .color(color)
                      .position(positionRequest.toEntity())
                      .hiddenRanges(
                        Objects.isNull(hiddenRanges)?
                        Collections.emptyList():
                        hiddenRanges 
                      )
                      .build();
    }
}
