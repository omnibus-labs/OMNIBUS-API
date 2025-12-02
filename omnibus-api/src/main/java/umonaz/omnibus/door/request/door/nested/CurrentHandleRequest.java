package umonaz.omnibus.door.request.door.nested;

import java.util.Map;
import lombok.Builder;
import umonaz.omnibus.door.rdb.command.param.CurrentHandleParam;

import umonaz.omnibus.global.annotation.VDUD;
import umonaz.omnibus.common.annotation.ExistDoorDecoration;
import static umonaz.omnibus.global.group.CrudGroup.*;

@Builder
public record CurrentHandleRequest(

    @ExistDoorDecoration(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @VDUD
    String handleId,

    Map<String, Object> settings
) {

    public CurrentHandleParam toParam() {
        return CurrentHandleParam.builder()
                                   .handleId(handleId)
                                   .settings(settings)
                                   .build();
    }
   
}
