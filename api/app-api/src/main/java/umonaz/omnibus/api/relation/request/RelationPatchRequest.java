package umonaz.omnibus.api.relation.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.constant.Status;

public record RelationPatchRequest(
        @JsonProperty(value = "status") Status status,
        @Size(max = 20, message = "관계명은 20자 이하여야 합니다.", groups = Patch.class) @JsonProperty(value = "relation")
                String relation) {

    @JsonIgnore
    @AssertTrue(message = "status 또는 relation 중 하나 이상의 값이 포함되어야 합니다.", groups = Patch.class)
    public boolean isAtLeastOneFieldPresent() {
        return status != null || relation != null;
    }

    @JsonIgnore
    @AssertTrue(message = "관계명은 빈 값일 수 없습니다.", groups = Patch.class)
    public boolean isRelationNotBlank() {
        return relation == null || !relation.isBlank();
    }

    public RelationPatchCommand toCommand() {
        return RelationPatchCommand.builder()
                .status(status)
                .relationName(relation == null ? null : relation.strip())
                .build();
    }
}
