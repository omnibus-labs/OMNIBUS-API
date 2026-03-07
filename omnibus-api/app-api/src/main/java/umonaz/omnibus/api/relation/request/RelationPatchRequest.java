package umonaz.omnibus.api.relation.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.constant.Status;

public record RelationPatchRequest(
    @NotNull(message = "값이 포함되어야 합니다.")
    @JsonProperty(value = "relation")
    Status status
) {

    public RelationPatchCommand toCommand() {
        return RelationPatchCommand.builder()
                                   .status(status)
                                   .build();
    }

}
