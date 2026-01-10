package umonaz.omnibus.interior.rdb.command.param;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.core.constant.FloorType;

@Builder
public record FloorParam(

    Double aspectRatio,

    FloorType floorType,

    Map<String, Object> pattern 
) {

    public FloorParam{
        if(Objects.isNull(pattern)){
            pattern = Collections.emptyMap();
        }
        if(Objects.isNull(floorType)){
            floorType = FloorType.NONE;
        }
        if(Objects.isNull(aspectRatio)){
            aspectRatio = 0.0;
        }

    }
}
