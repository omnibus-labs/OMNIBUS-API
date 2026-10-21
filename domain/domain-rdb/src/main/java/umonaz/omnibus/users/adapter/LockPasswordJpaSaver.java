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

    /** 동시에 들어온 최초 설정이 유니크 키에 걸리면 이미 설정한 것으로 번역한다 */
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
