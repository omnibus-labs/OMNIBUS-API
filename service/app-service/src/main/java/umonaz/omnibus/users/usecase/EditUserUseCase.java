package umonaz.omnibus.users.usecase;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.EditUserService;
import umonaz.omnibus.users.port.out.UserLoader;
import umonaz.omnibus.users.port.out.UserSaver;

@UseCase
@RequiredArgsConstructor
public class EditUserUseCase implements EditUserService {

    private final UserLoader userLoader;
    private final UserSaver userSaver;

    @Override
    @Transactional
    public Users attachDoorIfAbsent(final UUID userId, final Door door) {
        final Users user = userLoader.loadForUpdateById(userId);
        if (Objects.nonNull(user.getDoor())) {
            return user;
        }
        return userSaver.execute(user.setRelationShip(door));
    }
}
