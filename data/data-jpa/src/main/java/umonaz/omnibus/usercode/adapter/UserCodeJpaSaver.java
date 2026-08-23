package umonaz.omnibus.usercode.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.usercode.exception.UserCodeTakenException;
import umonaz.omnibus.usercode.port.out.UserCodeSaver;
import umonaz.omnibus.users.repository.UserRepository;

@Saver
@RequiredArgsConstructor
public class UserCodeJpaSaver implements UserCodeSaver {

    private final UserRepository userRepository;

    /**
     * 유니크 충돌을 도메인 예외로 번역한다.
     *
     * <p>충돌 시점에 트랜잭션은 rollback-only 로 표시되므로 예외를 삼키지 않고 그대로 올려 롤백시킨다.
     */
    @Override
    public void flushAssignment() {
        try {
            userRepository.flush();
        } catch (final DataIntegrityViolationException e) {
            throw new UserCodeTakenException();
        }
    }
}
