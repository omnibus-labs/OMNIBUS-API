package umonaz.omnibus.postit.domain.command;

import lombok.Builder;
import umonaz.omnibus.postit.domain.command.param.HiddenRangeParam;
import umonaz.omnibus.postit.domain.command.param.PositionParam;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.Postit;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Builder
public record PostitCommand(

    String message,

    Color color,

    PositionParam positionParam,

    List<HiddenRangeParam> hiddenRangeParams
) {
    
    public PostitCommand{
        if(Objects.isNull(hiddenRangeParams)){
            hiddenRangeParams = Collections.emptyList();
        }
    }

    public Postit toEntity(){
        return Postit.builder()
                      .message(message)
                      .color(color)
                      .position(positionParam.toEntity())
                      .hiddenRanges(
                        hiddenRangeParams.stream()
                                         .map(HiddenRangeParam::toEntity)
                                         .toList()
                      )
                      .build();
    }
}
