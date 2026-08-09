package umonaz.omnibus.api.relation.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.AssertTrue;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.relation.domain.command.RelationPatchCommand;
import umonaz.omnibus.relation.domain.model.constant.RelationName;
import umonaz.omnibus.relation.domain.model.constant.Status;

public record RelationPatchRequest(
        @JsonProperty(value = "status") Status status, @JsonProperty(value = "relation") String relation) {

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

    // expired는 서버(만료 배치)만 사용하는 내부 상태이므로 외부 요청으로는 지정할 수 없다.
    @JsonIgnore
    @AssertTrue(message = "status는 accepted 또는 rejected만 지원합니다.", groups = Patch.class)
    public boolean isStatusPatchable() {
        return status == null || Status.ACCEPTED.equals(status) || Status.REJECTED.equals(status);
    }

    // 지원하지 않는 관계명은 RelationName.of()가 RELATION-006(400)으로 거른다.
    public RelationPatchCommand toCommand() {
        return RelationPatchCommand.builder()
                .status(status)
                .relationName(relation == null ? null : RelationName.of(relation.strip()))
                .build();
    }
}
