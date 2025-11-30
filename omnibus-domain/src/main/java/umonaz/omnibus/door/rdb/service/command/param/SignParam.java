package umonaz.omnibus.door.rdb.service.command.param;

import java.util.Objects;

import lombok.Builder;

@Builder
public record SignParam(
    String signAssetsId,

    Double width,

    PositionParam position,

    Double aspectRatio
) {
    public SignParam{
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
            position = PositionParam.initialize();
        }
    }
}

