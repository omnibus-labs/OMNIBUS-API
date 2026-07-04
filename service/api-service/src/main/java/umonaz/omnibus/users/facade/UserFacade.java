package umonaz.omnibus.users.facade;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.DeleteUserService;
import umonaz.omnibus.users.port.in.EditUserService;
import umonaz.omnibus.users.port.in.GetUserService;
import umonaz.omnibus.users.service.UserService;

@Service
@RequiredArgsConstructor
public class UserFacade implements UserService {

    private final GetUserService getUserService;
    private final EditUserService editUserService;
    private final DeleteUserService deleteUserService;

    @Override
    public Users findUserByUserCode(String userCode) {
        return getUserService.execute(userCode);
    }

    @Override
    public Users findUser(String userId) {
        return getUserService.execute(UUID.fromString(userId));
    }

    @Override
    public List<Users> findUsers() {
        return getUserService.execute();
    }

    @Override
    public List<Users> findUsers(List<UUID> userIds) {
        return getUserService.execute(userIds);
    }

    @Override
    public List<Users> findUsers(String userId, Pageable pageable) {
        return getUserService.execute(UUID.fromString(userId), pageable);
    }

    @Override
    public <T> T findUsers(List<UUID> ids, Function<List<Users>, T> users) {
        List<Users> foundUsers = getUserService.execute(ids);
        return users.apply(foundUsers);
    }

    @Override
    public Users updateUser(Users user) {
        return editUserService.update(user);
    }

    @Override
    public void withdrawUser(UUID userId) {
        deleteUserService.withdraw(userId);
    }
}
