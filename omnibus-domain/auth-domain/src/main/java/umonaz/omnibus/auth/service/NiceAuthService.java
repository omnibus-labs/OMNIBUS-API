package umonaz.omnibus.auth.service;

import umonaz.omnibus.auth.domain.NiceVerifiedUser;

public non-sealed interface NiceAuthService extends AuthService {

    public boolean isRegistered();
    
    public boolean enroll( final NiceVerifiedUser niceVerifiedUser );
    
}
