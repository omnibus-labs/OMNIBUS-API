package umonaz.omnibus.users.usecase;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.GetUserService;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetUserUseCase implements GetUserService {

    private final UserLoader userLoader;

    @Override
    public Users execute(String userCode) {
        return userLoader.loadByUserCode(userCode);
    }

    @Override
    public Users execute(UUID userId) {
        return userLoader.loadWithDetailsById(userId);
    }

    @Override
    public Users executeForProfile(UUID userId) {
        return userLoader.loadWithDoorById(userId);
    }

    @Override
    public List<Users> execute() {
        return userLoader.load();
    }

    @Override
    public List<Users> execute(List<UUID> userIds) {
        return userLoader.loadByIds(userIds);
    }

    @Override
    public List<Users> execute(final UUID userId, Pageable pageable) {
        return userLoader.loadPageById(userId, pageable).getContent();
    }
}
