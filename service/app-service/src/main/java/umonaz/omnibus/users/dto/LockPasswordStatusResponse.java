package umonaz.omnibus.users.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LockPasswordStatusResponse(@Schema(description = "잠금 비밀번호 설정 여부", example = "true") boolean registered) {

    public static LockPasswordStatusResponse of(final boolean registered) {
        return new LockPasswordStatusResponse(registered);
    }
}
