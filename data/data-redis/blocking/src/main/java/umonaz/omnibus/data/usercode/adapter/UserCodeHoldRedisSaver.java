package umonaz.omnibus.data.usercode.adapter;

import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.data.usercode.repository.UserCodeHoldRedisRepository;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.port.out.UserCodeHoldSaver;

@Saver
@RequiredArgsConstructor
public class UserCodeHoldRedisSaver implements UserCodeHoldSaver {

    private final UserCodeHoldRedisRepository userCodeHoldRedisRepository;

    @Override
    public Optional<UserCodeHold> reserve(final UUID userId, final UserCode userCode) {
        return userCodeHoldRedisRepository.reserve(userId, userCode);
    }
}
