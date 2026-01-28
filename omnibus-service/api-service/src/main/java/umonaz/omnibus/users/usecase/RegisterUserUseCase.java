package umonaz.omnibus.users.usecase;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.rdb.entity.Users;
import umonaz.omnibus.users.rdb.port.in.RegisterUserService;
import umonaz.omnibus.users.rdb.port.out.UserSaver;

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
