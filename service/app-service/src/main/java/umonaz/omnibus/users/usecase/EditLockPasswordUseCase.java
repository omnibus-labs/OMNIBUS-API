package umonaz.omnibus.users.usecase;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.exception.LockPasswordAttemptsExceededException;
import umonaz.omnibus.users.exception.LockPasswordMismatchException;
import umonaz.omnibus.users.port.in.EditLockPasswordService;
import umonaz.omnibus.users.port.out.LockPasswordLoader;

@UseCase
@RequiredArgsConstructor
public class EditLockPasswordUseCase implements EditLockPasswordService {

    private final LockPasswordLoader lockPasswordLoader;

    /** 현재 비밀번호 확인은 잠금 해제와 실패 횟수를 같이 써서 변경으로 시도 제한을 우회하지 못한다 */
    @Override
    @Transactional(noRollbackFor = {LockPasswordMismatchException.class, LockPasswordAttemptsExceededException.class})
    public void change(final UUID userId, final String currentPassword, final String newPassword) {
        lockPasswordLoader.loadForUpdateByUserId(userId).change(currentPassword, newPassword, LocalDateTime.now());
    }
}
