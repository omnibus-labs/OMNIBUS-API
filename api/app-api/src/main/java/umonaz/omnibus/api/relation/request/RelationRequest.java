package umonaz.omnibus.api.relation.request;

import static umonaz.omnibus.common.CrudGroup.*;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.relation.domain.command.RelationCommand;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.validator.ValidUUID;

public record RelationRequest(
        // 서버는 관계명을 분류하지 않는다. 사용자가 앱에서 입력한 라벨("아빠", "옛 동료" 등)을 그대로 받는다.
        // relationName 은 enum 3종을 받던 시절의 키라, 배포 전 앱을 위해 별칭으로만 남긴다.
        @JsonProperty(value = "relation")
                @JsonAlias(value = "relationName")
                @NotBlank(
                        message = "관계명이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                @Size(
                        max = Relation.MAX_RELATION_NAME_LENGTH,
                        message = "관계명은 최대 10자입니다.",
                        groups = {Create.class, Update.class})
                @Pattern(
                        regexp = "^[^<>\\p{Cntrl}]*$",
                        message = "관계명에 사용할 수 없는 문자가 포함되어 있습니다.",
                        groups = {Create.class, Update.class})
                String relation,
        @ValidUUID(groups = {Create.class, Update.class})
                @NotBlank(
                        message = "값이 빈 값입니다.",
                        groups = {Create.class, Update.class})
                @NotNull(
                        message = "값이 포함되어야 합니다.",
                        groups = {Create.class, Update.class})
                String targetId) {

    // 검증 전에 다듬어야 " 아빠 " 가 10자 제한과 공백 검사에서 입력 그대로 평가된다.
    public RelationRequest {
        relation = relation == null ? null : relation.strip();
    }

    public RelationCommand toCommand() {
        return RelationCommand.builder()
                .relationName(relation)
                .targetId(targetId)
                .build();
    }
}
