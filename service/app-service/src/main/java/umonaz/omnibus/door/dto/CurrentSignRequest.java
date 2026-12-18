package umonaz.omnibus.door.dto;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.door.domain.command.param.CurrentSignParam;
import umonaz.omnibus.global.annotation.ExistDoorDecoration;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record CurrentSignRequest(
        @ExistDoorDecoration(
                        message = "해당 ID가 존재하지 않습니다",
                        groups = {Create.class, Update.class, Patch.class})
                @ValidUUID(groups = {Create.class, Update.class, Patch.class})
                @NotNull(message = "표지판 ID는 필수입니다", groups = Patch.class) String signId,
        Map<String, Object> settings) {

    public CurrentSignParam toParam() {
        return CurrentSignParam.builder().signId(signId).settings(settings).build();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CurrentSignRequest currentSignRequest)) return false;
        return Objects.equals(currentSignRequest.signId, this.signId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(signId);
    }
}
