package umonaz.omnibus.users.adapter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.users.domain.model.entity.UserLockPassword;
import umonaz.omnibus.users.exception.LockPasswordAlreadyRegisteredException;
import umonaz.omnibus.users.port.out.LockPasswordSaver;
import umonaz.omnibus.users.repository.UserLockPasswordRepository;

@Slf4j
@Saver
@RequiredArgsConstructor
public class LockPasswordJpaSaver implements LockPasswordSaver {

    private final UserLockPasswordRepository userLockPasswordRepository;

    @Override
    public void register(final UserLockPassword lockPassword) {
        try {
            userLockPasswordRepository.saveAndFlush(lockPassword);
        } catch (final DataIntegrityViolationException e) {
            log.warn("[LockPasswordRegister] 무결성 위반을 이미 설정함으로 번역한다", e);
            throw new LockPasswordAlreadyRegisteredException();
        }
    }
}
