package umonaz.omnibus.postits.domain.command;

import lombok.Builder;
import umonaz.omnibus.postits.domain.command.param.PositionParam;
import umonaz.omnibus.postits.domain.model.entity.Postit;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Builder
public record PostitsCommand(

    String message,

    String color,

    PositionParam positionParam,

    List<Map<String, Object>> hiddenRanges
) {
    
    public Postit toEntity(){
        return Postit.builder()
                      .message(message)
                      .color(color)
                      .position(positionParam.toEntity())
                      .hiddenRanges(
                        Objects.isNull(hiddenRanges)?
                        Collections.emptyList():
                        hiddenRanges 
                      )
                      .build();
    }
}
