package umonaz.omnibus.data.usercode.adapter;

import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.data.usercode.repository.UserCodeHoldRedisRepository;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.port.out.UserCodeHoldLoader;

@Loader
@RequiredArgsConstructor
public class UserCodeHoldRedisLoader implements UserCodeHoldLoader {

    private final UserCodeHoldRedisRepository userCodeHoldRedisRepository;

    @Override
    public Optional<UserCodeHold> loadById(final UUID holdId) {
        return userCodeHoldRedisRepository.findById(holdId);
    }

    @Override
    public Optional<UserCodeHold> loadByUserId(final UUID userId) {
        return userCodeHoldRedisRepository.findByUserId(userId);
    }
}
