package umonaz.omnibus.users.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.EnrollUserService;
import umonaz.omnibus.users.port.out.UserLoader;
import umonaz.omnibus.users.port.out.UserSaver;

@UseCase
@RequiredArgsConstructor
public class EnrollUserUseCase implements EnrollUserService {

    private final UserLoader userLoader;
    private final UserSaver userSaver;

    @Override
    @Transactional
    public Users enroll(final UUID userId) {
        Users user = userLoader.loadById(userId);
        if (user.getDoor() != null) {
            return user;
        }
        Door door = Door.builder().build();
        CurrentDoorDecoration cdd = CurrentDoorDecoration.builder().build();
        Room room = Room.empty();
        user.setRelationShip(door, cdd);
        user.setRelationShip(room);
        return userSaver.execute(user);
    }
}
