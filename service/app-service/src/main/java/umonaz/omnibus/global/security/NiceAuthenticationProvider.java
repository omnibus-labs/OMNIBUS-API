package umonaz.omnibus.global.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import umonaz.omnibus.RefreshTokenProvider;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.service.NiceAccountService;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.auth.domain.nice.NiceVerifiedUser;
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
                .transactionId(token.getTransactionId())
                .webTransactionId(token.getWebTransactionId())
                .build());

        Users user = niceAuthService.enroll(verifiedUser);

        return NiceAuthenticationToken.of(
                user.getRole().getAuthorities(), token, RefreshTokenProvider.generate(), user.getId());
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return NiceAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
