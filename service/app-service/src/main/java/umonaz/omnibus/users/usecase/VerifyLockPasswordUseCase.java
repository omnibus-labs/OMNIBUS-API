package umonaz.omnibus.users.usecase;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.exception.LockPasswordAttemptsExceededException;
import umonaz.omnibus.users.exception.LockPasswordMismatchException;
import umonaz.omnibus.users.port.in.VerifyLockPasswordService;
import umonaz.omnibus.users.port.out.LockPasswordLoader;

@UseCase
@RequiredArgsConstructor
public class VerifyLockPasswordUseCase implements VerifyLockPasswordService {

    private final LockPasswordLoader lockPasswordLoader;

    /** 틀려도 실패 횟수는 남아야 하므로 실패 예외에는 롤백하지 않는다 */
    @Override
    @Transactional(noRollbackFor = {LockPasswordMismatchException.class, LockPasswordAttemptsExceededException.class})
    public void verify(final UUID userId, final String rawPassword) {
        lockPasswordLoader.loadForUpdateByUserId(userId).verify(rawPassword, LocalDateTime.now());
    }
}
