package umonaz.omnibus.api.room.request.nested;

import static umonaz.omnibus.common.CrudGroup.*;

import java.util.Map;
import lombok.Builder;
import umonaz.omnibus.global.annotation.ExistInterior;
import umonaz.omnibus.room.rdb.command.param.CurrentFloorParam;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record CurrentFloorRequest(
        @ExistInterior(
                        message = "해당 ID가 존재하지 않습니다",
                        groups = {Create.class, Update.class, Patch.class})
                @ValidUUID(groups = {Create.class, Update.class, Patch.class})
                String floorId,
        Map<String, Object> settings) {

    public CurrentFloorParam toParam() {
        return CurrentFloorParam.builder()
                .floorId(this.floorId)
                .settings(settings)
                .build();
    }
}
