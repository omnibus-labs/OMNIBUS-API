package umonaz.omnibus.auth.service;

import java.util.Optional;

import umonaz.omnibus.auth.domain.AuthCommand;
import umonaz.omnibus.auth.domain.NiceVerifiedUser;

public sealed interface AuthService<U, C extends AuthCommand> permits AuthService.NiceAuthService {
    
    public U enroll( C command );

    public Optional<U> isRegistered( C command );

    public U register( C command );

    public non-sealed interface NiceAuthService<U> extends AuthService<U,NiceVerifiedUser> {}

}
