package umonaz.omnibus.api.users.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import umonaz.omnibus.common.CrudGroup.Delete;

public record DeleteUserRequest(
        @Schema(description = "탈퇴 사유 코드 (필수)", example = "LOW_USAGE")
                @NotNull(message = "탈퇴 사유를 선택해야 합니다.", groups = Delete.class) ReasonCode reasonCode,
        @Schema(
                        description = "상세 사유. reasonCode가 OTHER일 때 필수(5자 이상), 그 외에는 선택(최대 200자)",
                        example = "개선되었으면 하는 점이 있다면 알려주세요!")
                @Size(max = 200, message = "상세 사유는 200자 이하여야 합니다.", groups = Delete.class)
                String reasonDetail) {

    @JsonIgnore
    @AssertTrue(message = "기타 사유 선택 시 상세 사유를 5자 이상 입력해야 합니다.", groups = Delete.class)
    public boolean isReasonDetailValidForOther() {
        return reasonCode != ReasonCode.OTHER
                || (reasonDetail != null && reasonDetail.strip().length() >= 5);
    }
}
