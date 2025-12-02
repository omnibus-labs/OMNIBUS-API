package umonaz.omnibus.secrets.request;

import java.util.LinkedHashSet;
import java.util.Set;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.core.constant.SecretsType;
import umonaz.omnibus.secrets.request.nested.PositionRequest;

import static umonaz.omnibus.global.group.CrudGroup.*;

public record SecretsRequest(
    String text,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
    })
    SecretsType type,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
    })
    PositionRequest position,
    
    @JsonDeserialize(as = LinkedHashSet.class)
    @NotEmpty(message = "값이 빈 값입니다.", groups = Create.class)
    @NotNull(message = "값이 포함되어야 합니다.", groups = Create.class)
    Set<String> assetIds
) {

    public SecretsCommand toCommand(){
        return SecretsCommand.builder()
                             .text(text)
                             .type(type)
                             .positionParam(position.toParam())
                             .assetIds(assetIds)
                             .build();
    }
}
