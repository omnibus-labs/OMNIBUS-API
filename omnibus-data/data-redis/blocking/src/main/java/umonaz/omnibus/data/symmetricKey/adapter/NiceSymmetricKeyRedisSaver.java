package umonaz.omnibus.data.symmetricKey.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricKey;
import umonaz.omnibus.account.domain.port.NiceSymmetricKeySaver;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.data.symmetricKey.repository.NiceSymmetricKeyRepository;

@Saver
@RequiredArgsConstructor
public class NiceSymmetricKeyRedisSaver implements NiceSymmetricKeySaver {

    private final NiceSymmetricKeyRepository reativeNiceSymmetricKeyRepository;

    @Override
    public void execute( NiceSymmetricKey niceSymmetricKey ) {
        reativeNiceSymmetricKeyRepository.save( niceSymmetricKey );
    }
}
