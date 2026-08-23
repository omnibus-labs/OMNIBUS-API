package umonaz.omnibus.data.usercode.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.data.annotation.Deleter;
import umonaz.omnibus.data.usercode.repository.UserCodeHoldRedisRepository;
import umonaz.omnibus.usercode.domain.model.UserCodeHold;
import umonaz.omnibus.usercode.port.out.UserCodeHoldDeleter;

@Deleter
@RequiredArgsConstructor
public class UserCodeHoldRedisDeleter implements UserCodeHoldDeleter {

    private final UserCodeHoldRedisRepository userCodeHoldRedisRepository;

    @Override
    public void delete(final UserCodeHold hold) {
        userCodeHoldRedisRepository.delete(hold);
    }
}
