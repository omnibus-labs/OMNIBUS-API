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

    @Override
    public void flushAssignment() {
        try {
            userRepository.flush();
        } catch (final DataIntegrityViolationException e) {
            throw new UserCodeTakenException();
        }
    }
}
