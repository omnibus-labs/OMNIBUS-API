package umonaz.omnibus.room.request.nested;

import java.util.Map;
import lombok.Builder;
import umonaz.omnibus.common.annotation.ExistInterior;
import umonaz.omnibus.global.annotation.VDUD;
import umonaz.omnibus.room.rdb.command.param.CurrentFloorParam;

import static umonaz.omnibus.global.group.CrudGroup.*;

@Builder
public record CurrentFloorRequest(
        
    @ExistInterior(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @VDUD
    String floorId,

    Map<String, Object> settings
) {

    public CurrentFloorParam toParam(){
        return CurrentFloorParam.builder()
                                .floorId(this.floorId)
                                .settings(settings)
                                .build();
    }
} 
