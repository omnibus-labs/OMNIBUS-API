package umonaz.omnibus.decoration.domain.command;

import java.util.Objects;

import lombok.Builder;
import umonaz.omnibus.decoration.domain.command.param.GradientParam;

@Builder
public record PaintCommand(
    GradientParam gradient,

    String handleColorName,

    Double aspectRatio
) {

    public PaintCommand{
        if(Objects.isNull(gradient)){
            gradient = GradientParam.initialize();
        }
        if(Objects.isNull(aspectRatio)){
            aspectRatio = 0.0;
        }
        if(Objects.isNull(handleColorName)){
            handleColorName = new String();
        }
    }
} 
