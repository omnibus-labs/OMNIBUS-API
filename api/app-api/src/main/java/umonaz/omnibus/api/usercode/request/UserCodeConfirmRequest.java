package umonaz.omnibus.api.usercode.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.UUID;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.usercode.domain.command.UserCodeConfirmCommand;
import umonaz.omnibus.validator.ValidUUID;

/** 고유번호 확정 요청. hold 와 화면에 보였던 번호가 모두 일치해야 확정된다. */
public record UserCodeConfirmRequest(
        @Schema(description = "미리보기 응답의 holdId", example = "660e8400-e29b-41d4-a716-446655440000")
                @NotBlank(message = "holdId 는 필수입니다.", groups = Create.class)
                @ValidUUID(groups = Create.class)
                String holdId,
        @Schema(description = "확정할 고유번호. 미리보기 응답의 userCode 를 그대로 보낸다.", example = "APPLE-1832")
                @NotBlank(message = "고유번호는 필수입니다.", groups = Create.class)
                @Pattern(regexp = "^[A-Za-z]{2,10}-[0-9]{4}$", message = "고유번호 형식이 올바르지 않습니다.", groups = Create.class)
                String userCode) {

    public UserCodeConfirmCommand toCommand() {
        return UserCodeConfirmCommand.builder()
                .holdId(UUID.fromString(holdId))
                .userCode(userCode)
                .build();
    }
}
