package umonaz.omnibus.users.usecase;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.UserLockPassword;
import umonaz.omnibus.users.exception.LockPasswordAlreadyRegisteredException;
import umonaz.omnibus.users.port.in.RegisterLockPasswordService;
import umonaz.omnibus.users.port.out.LockPasswordLoader;
import umonaz.omnibus.users.port.out.LockPasswordSaver;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class RegisterLockPasswordUseCase implements RegisterLockPasswordService {

    private final UserLoader userLoader;
    private final LockPasswordLoader lockPasswordLoader;
    private final LockPasswordSaver lockPasswordSaver;

    /** 최초 1회만 받는다. 바꾸려면 현재 비밀번호를 확인하는 변경을 거친다 */
    @Override
    @Transactional
    public void register(final UUID userId, final String rawPassword) {
        if (lockPasswordLoader.existsByUserId(userId)) {
            throw new LockPasswordAlreadyRegisteredException();
        }
        lockPasswordSaver.register(UserLockPassword.register(userLoader.loadById(userId), rawPassword));
    }
}
