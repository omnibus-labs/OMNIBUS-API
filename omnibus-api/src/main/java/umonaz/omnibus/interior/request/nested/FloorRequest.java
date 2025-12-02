package umonaz.omnibus.interior.request.nested;

import java.util.Map;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.command.param.FloorParam;
import umonaz.omnibus.interior.rdb.core.constant.FloorType;

import static umonaz.omnibus.global.group.CrudGroup.*;

@Builder
public record FloorRequest(

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    Double aspectRatio,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    @JsonProperty("type")
    FloorType floorType,

    Map<String, Object> pattern 
) {

    public FloorParam toParam() {
        return FloorParam.builder()
                         .aspectRatio(aspectRatio)
                         .floorType(floorType)
                         .pattern(pattern)
                         .build();
    }
}
