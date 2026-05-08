package umonaz.omnibus.users.usecase;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.EditUserService;
import umonaz.omnibus.users.port.out.UserSaver;

@UseCase
@RequiredArgsConstructor
public class EditUserUseCase implements EditUserService {

    private final UserSaver userSaver;

    @Override
    @Transactional
    public Users update(Users user) {
        return userSaver.execute(user);
    }
}
