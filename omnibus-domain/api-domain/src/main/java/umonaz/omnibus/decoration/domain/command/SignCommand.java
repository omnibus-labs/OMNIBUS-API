package umonaz.omnibus.decoration.domain.command;

import java.util.Objects;

import lombok.Builder;
import umonaz.omnibus.decoration.domain.command.field.PositionField;

@Builder
public record SignCommand(
    String signAssetsId,

    Double width,

    PositionField position,

    Double aspectRatio
) {
    public SignCommand{
        if(Objects.isNull(signAssetsId)){
            signAssetsId = new String();
        }
        if(Objects.isNull(width)){
            width = 0.0;
        }
        if(Objects.isNull(aspectRatio)){
            aspectRatio = 0.0;
        }
        if(Objects.isNull(position)){
            position = PositionField.initialize();
        }
    }
}

