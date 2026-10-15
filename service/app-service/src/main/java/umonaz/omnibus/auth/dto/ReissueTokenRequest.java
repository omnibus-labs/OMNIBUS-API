package umonaz.omnibus.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 세션 토큰 재발급 요청.
 *
 * <p>리프레시 토큰을 쿼리 파라미터가 아니라 본문으로 받는다. 쿼리 문자열은 nginx 액세스 로그와 프록시 로그에 그대로 남고 Referer 헤더로도 새어 나가는데,
 * 이 값은 30일짜리 인증 자격증명이라 로그에 평문으로 적히면 안 된다.
 */
public record ReissueTokenRequest(
        @Schema(description = "발급받은 리프레시 토큰", requiredMode = Schema.RequiredMode.REQUIRED)
                @NotBlank(message = "리프레시 토큰을 입력해 주세요.")
                String refreshToken) {}
