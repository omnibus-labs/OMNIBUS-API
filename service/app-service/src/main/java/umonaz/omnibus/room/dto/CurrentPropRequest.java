package umonaz.omnibus.room.dto;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.NotNull;
import java.util.Map;
import lombok.Builder;
import umonaz.omnibus.global.annotation.ExistInterior;
import umonaz.omnibus.room.rdb.command.param.CurrentPropParam;
import umonaz.omnibus.validator.BoundedSettings;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record CurrentPropRequest(
        @ExistInterior(
                        message = "해당 ID가 존재하지 않습니다",
                        groups = {Create.class, Update.class, Patch.class})
                @ValidUUID(groups = {Create.class, Update.class, Patch.class})
                @NotNull(message = "소품 ID는 필수입니다", groups = Patch.class) String propId,
        @BoundedSettings(
                        message = "소품 설정 값이 허용된 크기를 넘었습니다",
                        groups = {Create.class, Update.class, Patch.class})
                Map<String, Object> settings) {

    public CurrentPropParam toParam() {
        return CurrentPropParam.builder().propId(propId).settings(settings).build();
    }
}
