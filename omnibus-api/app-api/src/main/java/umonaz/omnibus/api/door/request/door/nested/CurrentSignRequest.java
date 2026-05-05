package umonaz.omnibus.api.door.request.door.nested;

import static umonaz.omnibus.common.CrudGroup.*;

import java.util.Map;
import java.util.Objects;

import lombok.Builder;
import umonaz.omnibus.api.common.annotation.ExistDoorDecoration;
import umonaz.omnibus.door.domain.command.param.CurrentSignParam;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record CurrentSignRequest(

    @ExistDoorDecoration(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @ValidUUID
    String signId,

    Map<String, Object> settings
) {

    public CurrentSignParam toParam() {
        return CurrentSignParam.builder()
                                   .signId(signId)
                                   .settings(settings)
                                   .build();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CurrentSignRequest currentSignRequest)) return false;
        // Only compare the ID, ignore the timestamp
        return Objects.equals( currentSignRequest.signId, this.signId );
    }
}