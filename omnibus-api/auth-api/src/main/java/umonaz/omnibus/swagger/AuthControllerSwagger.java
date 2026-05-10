package umonaz.omnibus.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.response.TokenResponse;

@Tag(name = "Auth", description = "인증 API")
public interface AuthControllerSwagger {

    @Operation(description = "토큰을 발급합니다(리프레쉬 갱신, 세션 조회).", summary = "토큰 발급")
    public ApiEntity<TokenResponse> token(
            final Authentication authentication, final HttpServletRequest request, final HttpServletResponse response);

    @Operation(description = "세션 토큰을 재발급합니다.", summary = "세션 토큰 재발급")
    public ApiEntity<TokenResponse> reissueToken(
            final String refreshToken, final HttpServletRequest request, final HttpServletResponse response);
}
