package umonaz.omnibus.users.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import umonaz.omnibus.users.domain.model.entity.UserLockPassword;

/** 잠금 비밀번호 변경 */
public record LockPasswordPatchRequest(
        @Schema(description = "현재 비밀번호 (숫자 4자리)", example = "1234")
                @NotNull(message = "현재 비밀번호를 입력해 주세요.") @Pattern(regexp = UserLockPassword.FORMAT, message = "비밀번호는 숫자 4자리여야 합니다.")
                String currentPassword,
        @Schema(description = "새 비밀번호 (숫자 4자리)", example = "5678")
                @NotNull(message = "새 비밀번호를 입력해 주세요.") @Pattern(regexp = UserLockPassword.FORMAT, message = "비밀번호는 숫자 4자리여야 합니다.")
                String newPassword) {}
