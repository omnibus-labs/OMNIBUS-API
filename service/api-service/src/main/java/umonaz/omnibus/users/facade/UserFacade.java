package umonaz.omnibus.users.facade;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import umonaz.omnibus.auth.domain.Token;
import umonaz.omnibus.auth.port.TokenDeleter;
import umonaz.omnibus.auth.port.TokenLoader;
import umonaz.omnibus.consent.domain.command.OnboardConsentCommand;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.command.UserSettingsPatchCommand;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.DeleteUserService;
import umonaz.omnibus.users.port.in.EditMyProfileService;
import umonaz.omnibus.users.port.in.EditUserService;
import umonaz.omnibus.users.port.in.EditUserSettingService;
import umonaz.omnibus.users.port.in.EnrollUserService;
import umonaz.omnibus.users.port.in.GetUserService;
import umonaz.omnibus.users.port.in.GetUserSettingService;
import umonaz.omnibus.users.service.UserService;

@Service
@RequiredArgsConstructor
public class UserFacade implements UserService {

    private final GetUserService getUserService;
    private final EditUserService editUserService;
    private final EnrollUserService enrollUserService;
    private final DeleteUserService deleteUserService;
    private final GetUserSettingService getUserSettingService;
    private final EditUserSettingService editUserSettingService;
    private final EditMyProfileService editMyProfileService;
    private final TokenLoader tokenLoader;
    private final TokenDeleter tokenDeleter;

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
    public Users attachDoorIfAbsent(final UUID userId, final Door door) {
        return editUserService.attachDoorIfAbsent(userId, door);
    }

    @Override
    public Users enrollUser(UUID userId, OnboardConsentCommand consent) {
        return enrollUserService.enroll(userId, consent);
    }

    @Override
    public void withdrawUser(UUID userId) {
        // Redis 조회는 JPA 트랜잭션 시작 전에 수행 — 트랜잭션 컨텍스트 간섭 방지
        Optional<Token> token = tokenLoader.loadByUserId(userId);
        deleteUserService.withdraw(userId);
        token.ifPresent(t -> tokenDeleter.deleteById(t.getId()));
    }

    @Override
    public Users findMyProfile(UUID userId) {
        return getUserService.executeForProfile(userId);
    }

    @Override
    public Users patchMyProfileImage(UUID userId, UUID profileImageAssetId) {
        return editMyProfileService.patchProfileImage(userId, profileImageAssetId);
    }

    @Override
    public Users findUserSetting(UUID userId) {
        return getUserSettingService.execute(userId);
    }

    @Override
    public Users patchUserSetting(UUID userId, UserSettingsPatchCommand command) {
        return editUserSettingService.patch(userId, command);
    }
}
