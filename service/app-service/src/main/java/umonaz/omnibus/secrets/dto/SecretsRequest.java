package umonaz.omnibus.secrets.dto;

import static umonaz.omnibus.common.CrudGroup.*;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Builder;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.core.constant.SecretsType;
import umonaz.omnibus.validator.ValidUUID;

@Builder
public record SecretsRequest(
        @Size(
                        max = 255,
                        message = "비밀 내용은 255자 이하여야 합니다.",
                        groups = {Create.class, Patch.class})
                String text,
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {
                            Create.class,
                        })
                SecretsType type,
        @Valid
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {
                            Create.class,
                        })
                PositionRequest position,
        @JsonDeserialize(as = LinkedHashSet.class) // 앱이 보낸 순서 유지
                @ValidUUID(groups = {Create.class, Patch.class})
                Set<String> assetIds) {

    public SecretsCommand toCommand() {
        return SecretsCommand.builder()
                .text(text)
                .type(type)
                .positionParam(position != null ? position.toParam() : null)
                .assetIds(assetIds)
                .build();
    }
}
