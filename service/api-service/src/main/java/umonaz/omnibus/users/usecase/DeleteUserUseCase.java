package umonaz.omnibus.users.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.DeleteUserService;
import umonaz.omnibus.users.port.out.UserDeleter;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class DeleteUserUseCase implements DeleteUserService {

    private final UserLoader userLoader;
    private final UserDeleter userDeleter;

    @Override
    @Transactional
    public void withdraw(final UUID userId) {
        Users user = userLoader.loadWithDoorById(userId);
        userDeleter.execute(user);
    }
}
