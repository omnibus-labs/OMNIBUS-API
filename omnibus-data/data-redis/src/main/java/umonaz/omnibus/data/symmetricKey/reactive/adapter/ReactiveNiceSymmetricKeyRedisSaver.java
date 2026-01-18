package umonaz.omnibus.data.symmetricKey.reactive.adapter;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.NiceSymmetricKey;
import umonaz.omnibus.account.domain.port.out.reactive.ReactiveNiceSymmetricKeySaver;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.data.symmetricKey.reactive.repository.ReativeNiceSymmetricKeyRepository;

@Saver
@RequiredArgsConstructor
public class ReactiveNiceSymmetricKeyRedisSaver implements ReactiveNiceSymmetricKeySaver {

    private final ReativeNiceSymmetricKeyRepository reativeNiceSymmetricKeyRepository;

    public Mono<NiceSymmetricKey> execute( NiceSymmetricKey niceSymmetricKey ) {
        return reativeNiceSymmetricKeyRepository.save( niceSymmetricKey );
    }
}
