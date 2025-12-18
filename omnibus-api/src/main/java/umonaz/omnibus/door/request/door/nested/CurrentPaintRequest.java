package umonaz.omnibus.door.request.door.nested;

import static umonaz.omnibus.common.CrudGroup.*;

import java.util.Map;
import lombok.Builder;

import umonaz.omnibus.door.rdb.command.param.CurrentPaintParam;
import umonaz.omnibus.validator.ValidUUID;
import umonaz.omnibus.common.annotation.ExistDoorDecoration;

@Builder
public record CurrentPaintRequest(

    @ExistDoorDecoration(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @ValidUUID
    String paintId,

    Map<String, Object> settings
) {

    public CurrentPaintParam toParam() {
        return CurrentPaintParam.builder()
                                   .paintId(paintId)
                                   .settings(settings)
                                   .build();
    }

}