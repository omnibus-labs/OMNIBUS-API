package umonaz.omnibus.usercode.adapter;

import java.util.List;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.exception.InvalidUserCodeException;
import umonaz.omnibus.usercode.port.out.UserCodeLoader;
import umonaz.omnibus.users.repository.UserRepository;

@Loader
@RequiredArgsConstructor
public class UserCodeJpaLoader implements UserCodeLoader {

    private final UserRepository userRepository;

    @Override
    public List<Integer> loadAssignedSuffixes(final String prefix) {
        return userRepository.findUserCodesByPrefix(prefix).stream()
                .map(this::toSuffix)
                .filter(suffix -> suffix > 0)
                .toList();
    }

    private int toSuffix(final String userCode) {
        try {
            return UserCode.parse(userCode).suffix();
        } catch (final InvalidUserCodeException e) {
            return -1;
        }
    }
}
