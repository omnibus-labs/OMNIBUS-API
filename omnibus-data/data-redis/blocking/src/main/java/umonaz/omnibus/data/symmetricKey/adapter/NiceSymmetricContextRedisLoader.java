package umonaz.omnibus.data.symmetricKey.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;
import umonaz.omnibus.account.domain.port.NiceSymmetricContextLoader;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.data.symmetricKey.repository.NiceSymmetricKeyRepository;

@Loader
@RequiredArgsConstructor
public class NiceSymmetricContextRedisLoader implements NiceSymmetricContextLoader {

    private final NiceSymmetricKeyRepository NiceSymmetricKeyRepository;
    
    @Override
    public NiceSymmetricContext loadById(String tokenVersionId) {
        return NiceSymmetricKeyRepository.findById( tokenVersionId )
                                         .orElseThrow( () -> new UnsupportedOperationException("아직 구현중입니다!") )
                                         .getNiceSymmetricContext();
    }

}
