package umonaz.omnibus.service;

import org.springframework.boot.autoconfigure.security.SecurityProperties.User;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.auth.domain.NiceVerifiedUser;
import umonaz.omnibus.auth.service.NiceAuthService;
import umonaz.omnibus.users.rdb.entity.Users;
import umonaz.omnibus.users.rdb.service.RegisterUserService;
import umonaz.omnibus.users.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class NiceAuthFacade implements NiceAuthService, RegisterUserService{

    private final UserRepository userRepository;
    
    @Override
    public boolean isRegistered() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'isRegistered'");
    }

    @Override
    public boolean enroll(NiceVerifiedUser niceVerifiedUser) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'enroll'");
    }

    @Override
    public Users register(Users user) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'register'");
    }
    

}
