package umonaz.omnibus.api.room.request.nested;

import static umonaz.omnibus.common.CrudGroup.*;

import java.util.Map;
import lombok.Builder;
import umonaz.omnibus.api.common.annotation.ExistInterior;
import umonaz.omnibus.room.rdb.command.param.CurrentWallParam;
import umonaz.omnibus.validator.ValidUUID;


@Builder
public record CurrentWallRequest(
    
    @ExistInterior(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @ValidUUID
    String wallId,

    Map<String, Object> settings
) {

    public CurrentWallParam toParam(){
        return CurrentWallParam.builder()
                                .wallId(wallId)
                                .settings(settings)
                                .build();
    }
} 
