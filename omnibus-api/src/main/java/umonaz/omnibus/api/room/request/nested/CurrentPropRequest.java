package umonaz.omnibus.api.room.request.nested;

import static umonaz.omnibus.common.CrudGroup.*;

import java.util.Map;
import lombok.Builder;
import umonaz.omnibus.api.common.annotation.ExistInterior;
import umonaz.omnibus.room.rdb.command.param.CurrentPropParam;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record CurrentPropRequest(

    @ExistInterior(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @ValidUUID
    String propId,

    Map<String, Object> settings
) {

    public CurrentPropParam toParam(){
        return CurrentPropParam.builder()
                                .propId(propId)
                                .settings(settings)
                                .build();
    }

} 