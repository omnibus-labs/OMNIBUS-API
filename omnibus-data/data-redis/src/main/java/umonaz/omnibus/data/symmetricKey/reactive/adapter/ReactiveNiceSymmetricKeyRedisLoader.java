package umonaz.omnibus.data.symmetricKey.reactive.adapter;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;
import umonaz.omnibus.account.domain.port.out.reactive.ReactiveNiceSymmetricContextLoader;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.data.symmetricKey.reactive.repository.ReativeNiceSymmetricKeyRepository;

@Loader
@RequiredArgsConstructor
public class ReactiveNiceSymmetricKeyRedisLoader implements ReactiveNiceSymmetricContextLoader{

    private final ReativeNiceSymmetricKeyRepository reativeNiceSymmetricKeyRepository;
    
    @Override
    public Mono<NiceSymmetricContext> loadById(String tokenVersionId) {
        return reativeNiceSymmetricKeyRepository.findById( tokenVersionId );
    }

}
