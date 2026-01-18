package umonaz.omnibus.data.symmetricKey.blocking.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.account.domain.model.NiceSymmetricKey;
import umonaz.omnibus.account.domain.port.out.blocking.NiceSymmetricKeySaver;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.data.symmetricKey.blocking.repository.NiceSymmetricKeyRepository;

@Saver
@RequiredArgsConstructor
public class NiceSymmetricKeyRedisSaver implements NiceSymmetricKeySaver {

    private final NiceSymmetricKeyRepository niceSymmetricKeyRepository;

    public NiceSymmetricKey execute( NiceSymmetricKey niceSymmetricKey ) {
        return niceSymmetricKeyRepository.save( niceSymmetricKey );
    }

}
