package umonaz.omnibus.door.request.door.nested;

import java.util.Map;
import lombok.Builder;

import umonaz.omnibus.global.annotation.VDUD;
import umonaz.omnibus.common.annotation.ExistDoorDecoration;
import umonaz.omnibus.door.rdb.command.param.CurrentSignParam;

import static umonaz.omnibus.global.group.CrudGroup.*;

@Builder
public record CurrentSignRequest(

    @ExistDoorDecoration(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @VDUD
    String signId,

    Map<String, Object> settings
) {

    public CurrentSignParam toParam() {
        return CurrentSignParam.builder()
                                   .signId(signId)
                                   .settings(settings)
                                   .build();
    }
}