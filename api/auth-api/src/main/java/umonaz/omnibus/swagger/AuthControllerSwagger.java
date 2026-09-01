package umonaz.omnibus.swagger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import umonaz.omnibus.request.ReissueTokenRequest;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.response.TokenResponse;
import umonaz.omnibus.support.LoginToken;

@Tag(name = "Auth", description = "인증 API")
public interface AuthControllerSwagger {

    @Operation(description = "토큰을 발급합니다(리프레쉬 갱신, 세션 조회).", summary = "토큰 발급")
    public ApiEntity<TokenResponse> token(
            final Authentication authentication, final HttpServletRequest request, final HttpServletResponse response);

    @Operation(
            description = "리프레시 토큰으로 세션 토큰을 재발급합니다. "
                    + "리프레시 토큰은 30일짜리 인증 자격증명이라 쿼리 파라미터가 아니라 **요청 본문**으로 보냅니다 — "
                    + "쿼리 문자열은 액세스 로그와 Referer 헤더에 평문으로 남습니다. "
                    + "재발급에 성공하면 리프레시 토큰이 **새 값으로 교체**되어 응답에 실려 나가며, 요청에 쓴 토큰은 그 즉시 무효가 됩니다. "
                    + "클라이언트는 응답의 refreshToken 을 반드시 저장해야 다음 재발급이 가능합니다.",
            summary = "세션 토큰 재발급")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "재발급 성공 (응답의 refreshToken 은 새 값이다)"),
        @ApiResponse(responseCode = "400", description = "refreshToken 이 비어 있음"),
        @ApiResponse(responseCode = "404", description = "저장된 리프레시 토큰을 찾을 수 없음 (이미 회전되었거나 로그아웃됨)")
    })
    public ApiEntity<TokenResponse> reissueToken(
            @Valid final ReissueTokenRequest reissueTokenRequest,
            final HttpServletRequest request,
            final HttpServletResponse response);

    @Operation(
            description = "현재 로그인한 사용자를 로그아웃합니다. 서버에 저장된 refresh token 을 삭제하고 현재 HTTP 세션을 무효화합니다. "
                    + "요청 본문은 필요 없으며, 로그인 세션(X-Auth-Token)으로 대상 사용자를 식별합니다. "
                    + "호출 이후 기존 refresh token 으로 세션 토큰을 재발급할 수 없습니다.",
            summary = "로그아웃")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "로그아웃 성공 (저장된 토큰이 없어도 성공)"),
        @ApiResponse(responseCode = "401", description = "세션이 없거나 만료됨")
    })
    public ApiEntity<Void> logout(
            @Parameter(hidden = true) @LoginToken UUID loginUserId,
            @Parameter(hidden = true) HttpServletRequest request);
}
