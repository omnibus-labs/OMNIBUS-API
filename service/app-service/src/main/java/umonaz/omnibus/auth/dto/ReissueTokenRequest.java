package umonaz.omnibus.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ReissueTokenRequest(
        @Schema(description = "발급받은 리프레시 토큰", requiredMode = Schema.RequiredMode.REQUIRED)
                @NotBlank(message = "리프레시 토큰을 입력해 주세요.")
                String refreshToken) {}
