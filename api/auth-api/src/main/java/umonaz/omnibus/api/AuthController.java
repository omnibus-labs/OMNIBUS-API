package umonaz.omnibus.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umonaz.omnibus.response.ApiEntity;
import umonaz.omnibus.response.TokenResponse;
import umonaz.omnibus.service.UserCredentialService;
import umonaz.omnibus.support.LoginToken;
import umonaz.omnibus.swagger.AuthControllerSwagger;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/auth")
public class AuthController implements AuthControllerSwagger {

    private final UserCredentialService userCredentialService;

    @Override
    @RequestMapping(value = "/token", method = RequestMethod.GET)
    public ApiEntity<TokenResponse> token(
            final Authentication authentication, final HttpServletRequest request, final HttpServletResponse response) {
        return ApiEntity.ok(TokenResponse.of(userCredentialService.issueToken(
                (String) authentication.getPrincipal(), (String) authentication.getDetails(), request, response)));
    }

    @Override
    @RequestMapping(value = "/reissue/token", method = RequestMethod.GET)
    public ApiEntity<TokenResponse> reissueToken(
            @RequestParam(value = "refreshToken") final String refreshToken,
            final HttpServletRequest request,
            final HttpServletResponse response) {
        return ApiEntity.ok(TokenResponse.of(userCredentialService.reissueToken(refreshToken, request, response)));
    }

    @Override
    @RequestMapping(value = "/logout", method = RequestMethod.POST)
    public ApiEntity<Void> logout(@LoginToken final UUID loginUserId, final HttpServletRequest request) {
        userCredentialService.logout(loginUserId);
        SecurityContextHolder.clearContext();
        Optional.ofNullable(request.getSession(false)).ifPresent(HttpSession::invalidate);
        return ApiEntity.ok();
    }
}
