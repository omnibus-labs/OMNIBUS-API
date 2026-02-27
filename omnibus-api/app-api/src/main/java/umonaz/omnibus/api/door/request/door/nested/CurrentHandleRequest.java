package umonaz.omnibus.api.door.request.door.nested;

import static umonaz.omnibus.common.CrudGroup.*;

import java.util.Map;
import lombok.Builder;
import umonaz.omnibus.api.common.annotation.ExistDoorDecoration;
import umonaz.omnibus.door.domain.command.param.CurrentHandleParam;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record CurrentHandleRequest(

    @ExistDoorDecoration(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @ValidUUID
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
