package umonaz.omnibus.api.users.request;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.validator.ValidUUID;

/**
 * 본인 프로필 부분 수정 요청.
 *
 * <p>프로필 이미지만 수정할 수 있다. name·phoneNumber 는 NICE 본인인증으로 검증된 공인 정보라 사용자가 직접 바꿀 수 없고, NICE 재인증 결과로만
 * 갱신된다.
 *
 * <p>저장소의 다른 PATCH({@link UserSettingsPatchRequest})와 마찬가지로 명시적 null 과 미전송을 구분하지 않는다. 그래서 "이미지 해제"를
 * null 로 표현하지 않고 {@code removeProfileImage} 로 분리했다. 두 필드 중 정확히 하나만 지정해야 한다.
 */
public record UserMePatchRequest(
        @Schema(
                        description = "연결할 Asset ID. POST /api/asset/upload 응답의 id 를 그대로 보낸다.",
                        example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
                @ValidUUID(groups = Patch.class)
                String profileImageAssetId,
        @Schema(description = "프로필 이미지 해제 여부. true 면 프로필 이미지를 비운다.", example = "false") Boolean removeProfileImage,
        /**
         * 허용하지 않는 필드를 담아 400 으로 거부하기 위한 수집용. 응답 스키마에는 노출하지 않는다.
         *
         * <p>{@code @JsonIgnoreProperties(ignoreUnknown = false)} 로는 막을 수 없다. 그 애노테이션은 true 일 때만
         * 우선하고, false 면 전역 {@code FAIL_ON_UNKNOWN_PROPERTIES} 가 결정하는데 Spring Boot 는 이를 꺼 둔다. 전역
         * 설정을 켜면 저장소의 모든 DTO 역직렬화 의미가 바뀌므로 이 DTO 에서만 수집해 검증한다.
         */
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

    /** 연결할 Asset ID. 해제 요청이면 {@code null}. */
    public UUID toAssetId() {
        return Objects.isNull(profileImageAssetId) ? null : UUID.fromString(profileImageAssetId);
    }
}
