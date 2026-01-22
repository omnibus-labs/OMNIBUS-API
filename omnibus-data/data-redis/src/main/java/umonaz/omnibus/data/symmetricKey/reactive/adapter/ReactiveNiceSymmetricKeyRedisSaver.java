package umonaz.omnibus.data.symmetricKey.reactive.adapter;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricKey;
import umonaz.omnibus.account.domain.port.out.reactive.ReactiveNiceSymmetricKeySaver;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.data.symmetricKey.reactive.repository.ReativeNiceSymmetricKeyRepository;

@Saver
@RequiredArgsConstructor
public class ReactiveNiceSymmetricKeyRedisSaver implements ReactiveNiceSymmetricKeySaver {

    private final ReativeNiceSymmetricKeyRepository reativeNiceSymmetricKeyRepository;

    @Override
    public Mono<Void> execute( NiceSymmetricKey niceSymmetricKey ) {
        return reativeNiceSymmetricKeyRepository.save( niceSymmetricKey );
    }
}
