package umonaz.omnibus.api.relation.request;

import static umonaz.omnibus.common.CrudGroup.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.validator.ValidUUID;

public record RelationRequest(
        @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                @Size(
                        max = 5,
                        groups = {Create.class, Update.class})
                String relationName,
        @ValidUUID(groups = {Create.class, Update.class})
                @NotBlank(
                        message = "값이 빈 값입니다.",
                        groups = {Create.class, Update.class})
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                String targetId) {

    public RelationCommand toCommand() {
        return RelationCommand.builder()
                .relationName(relationName.strip())
                .targetId(targetId)
                .build();
    }
}
