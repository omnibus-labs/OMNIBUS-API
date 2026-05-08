package umonaz.omnibus.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.service.NiceAccountService;
import umonaz.omnibus.auth.domain.NiceAuthenticationToken;
import umonaz.omnibus.auth.domain.NiceVerifiedUser;
import umonaz.omnibus.auth.service.AuthService;
import umonaz.omnibus.users.domain.model.entity.Users;

@Component
@RequiredArgsConstructor
public class NiceAuthenticationProvider implements AuthenticationProvider {

    private final AuthService.NiceAuthService<Users> niceAuthService;
    private final NiceAccountService niceAccountService;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {

        NiceAuthenticationToken token = (NiceAuthenticationToken) authentication;

        NiceVerifiedUser verifiedUser = niceAccountService.authenticate(NiceCallbackCommand.builder()
                                                          .encData(token.getEncData())
                                                          .integrityValue(token.getIntegrityValue())
                                                          .tokenVersionId(token.getTokenVersionId())
                                                          .build());

        Users user = niceAuthService.enroll(verifiedUser);

        return NiceAuthenticationToken.of( token, JwtProvider.generateRefreshToken(user.getId()), user );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return NiceAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
