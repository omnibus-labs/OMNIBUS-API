package umonaz.omnibus.data.symmetricKey.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.account.domain.port.NiceSymmetricContextDeleter;
import umonaz.omnibus.data.annotation.Deleter;
import umonaz.omnibus.data.symmetricKey.repository.NiceSymmetricKeyRepository;

@Deleter
@RequiredArgsConstructor
public class NiceSymmetricContextRedisDeleter implements NiceSymmetricContextDeleter {

    private final NiceSymmetricKeyRepository niceSymmetricKeyRepository;

    @Override
    public void deleteById(final String transactionId) {
        niceSymmetricKeyRepository.deleteById(transactionId);
    }
}
