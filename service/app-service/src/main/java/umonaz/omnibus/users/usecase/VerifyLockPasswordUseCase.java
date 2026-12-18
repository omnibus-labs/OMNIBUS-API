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

    @Override
    @Transactional(noRollbackFor = {LockPasswordMismatchException.class, LockPasswordAttemptsExceededException.class})
    public void verify(final UUID userId, final String rawPassword) {
        lockPasswordLoader.loadForUpdateByUserId(userId).verify(rawPassword, LocalDateTime.now());
    }
}
