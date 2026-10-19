package umonaz.omnibus.users.adapter;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.users.domain.model.entity.UserLockPassword;
import umonaz.omnibus.users.exception.LockPasswordNotRegisteredException;
import umonaz.omnibus.users.port.out.LockPasswordLoader;
import umonaz.omnibus.users.repository.UserLockPasswordRepository;

@Loader
@RequiredArgsConstructor
public class LockPasswordJpaLoader implements LockPasswordLoader {

    private final UserLockPasswordRepository userLockPasswordRepository;

    @Override
    public boolean existsByUserId(final UUID userId) {
        return userLockPasswordRepository.existsByUserId(userId);
    }

    @Override
    public UserLockPassword loadForUpdateByUserId(final UUID userId) {
        return userLockPasswordRepository
                .findForUpdateByUserId(userId)
                .orElseThrow(LockPasswordNotRegisteredException::new);
    }
}
