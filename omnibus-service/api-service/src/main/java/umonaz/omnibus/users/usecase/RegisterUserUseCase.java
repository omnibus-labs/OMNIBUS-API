package umonaz.omnibus.users.usecase;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.RegisterUserService;
import umonaz.omnibus.users.port.out.UserSaver;

@UseCase
@RequiredArgsConstructor
public class RegisterUserUseCase implements RegisterUserService{

    private final UserSaver userSaver;

    @Override
    @Transactional
    public Users register(Users user) {
        return userSaver.execute( user );
    }
    
}
