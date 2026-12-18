package umonaz.omnibus.relation.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;

public record RelationPatchRequest(
        @JsonProperty(value = "status") Status status,
        @JsonProperty(value = "relation")
                @Size(
                        min = 1,
                        max = Relation.MAX_RELATION_NAME_LENGTH,
                        message = "관계명은 1~10자입니다.",
                        groups = Patch.class)
                @Pattern(regexp = "^[^<>\\p{Cntrl}]*$", message = "관계명에 사용할 수 없는 문자가 포함되어 있습니다.", groups = Patch.class)
                String relation) {

    public RelationPatchRequest {
        relation = relation == null ? null : relation.strip();
    }

    @JsonIgnore
    @AssertTrue(message = "status 또는 relation 중 하나 이상의 값이 포함되어야 합니다.", groups = Patch.class)
    public boolean isAtLeastOneFieldPresent() {
        return status != null || relation != null;
    }

    @JsonIgnore
    @AssertTrue(message = "status는 accepted 또는 rejected만 지원합니다.", groups = Patch.class)
    public boolean isStatusPatchable() {
        return status == null || Status.ACCEPTED.equals(status) || Status.REJECTED.equals(status);
    }

    public RelationPatchCommand toCommand() {
        return RelationPatchCommand.builder()
                .status(status)
                .relationName(relation)
                .build();
    }
}
