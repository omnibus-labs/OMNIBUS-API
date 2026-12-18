package umonaz.omnibus.users.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.validator.ValidUUID;

public record UserMePatchRequest(
        @Schema(
                        description = "연결할 Asset ID. POST /api/asset/upload 응답의 id 를 그대로 보낸다.",
                        example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
                @ValidUUID(groups = Patch.class)
                String profileImageAssetId,
        @Schema(description = "프로필 이미지 해제 여부. true 면 프로필 이미지를 비운다.", example = "false") Boolean removeProfileImage,
        @Schema(hidden = true) @JsonAnySetter Map<String, Object> unknownFields) {

    @JsonIgnore
    @AssertTrue(message = "profileImageAssetId 또는 removeProfileImage 중 하나만 지정해야 합니다.", groups = Patch.class)
    public boolean isExactlyOneImageActionPresent() {
        return Objects.nonNull(profileImageAssetId) ^ Boolean.TRUE.equals(removeProfileImage);
    }

    @JsonIgnore
    @AssertTrue(message = "수정할 수 없는 필드입니다. 이름과 연락처는 NICE 재인증으로만 갱신됩니다.", groups = Patch.class)
    public boolean isOnlyAllowedFieldsPresent() {
        return Objects.isNull(unknownFields) || unknownFields.isEmpty();
    }

    public UUID toAssetId() {
        return Objects.isNull(profileImageAssetId) ? null : UUID.fromString(profileImageAssetId);
    }
}
