package umonaz.omnibus.users.service;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import org.springframework.data.domain.Pageable;
import umonaz.omnibus.consent.domain.command.OnboardConsentCommand;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.command.UserSettingsPatchCommand;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface UserService {

    public Users findUserByUserCode(final String userCode);

    public Users findUser(final String userId);

    public List<Users> findUsers();

    public List<Users> findUsers(final List<UUID> userIds);

    public List<Users> findUsers(final String userId, Pageable pageable);

    public <T> T findUsers(List<UUID> ids, Function<List<Users>, T> users);

    public Users attachDoorIfAbsent(final UUID userId, final Door door);

    public Users enrollUser(UUID userId, OnboardConsentCommand consent);

    public void withdrawUser(UUID userId);

    public Users findMyProfile(UUID userId);

    public Users patchMyProfileImage(UUID userId, UUID profileImageAssetId);

    public Users findUserSetting(UUID userId);

    public Users patchUserSetting(UUID userId, UserSettingsPatchCommand command);

    public boolean hasLockPassword(UUID userId);

    public void registerLockPassword(UUID userId, String password);

    public void verifyLockPassword(UUID userId, String password);

    public void changeLockPassword(UUID userId, String currentPassword, String newPassword);
}
