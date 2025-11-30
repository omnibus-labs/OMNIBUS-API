package umonaz.omnibus.door.rdb.service.command.param;

import java.util.Objects;

import lombok.Builder;
import umonaz.omnibus.door.rdb.service.command.GradientCommand;

@Builder
public record PaintParam(
    GradientCommand gradient,

    String handleColorName,

    Double aspectRatio
) {

    public PaintParam{
        if(Objects.isNull(gradient)){
            gradient = GradientCommand.initialize();
        }
        if(Objects.isNull(aspectRatio)){
            aspectRatio = 0.0;
        }
        if(Objects.isNull(handleColorName)){
            handleColorName = new String();
        }
    }
} 
