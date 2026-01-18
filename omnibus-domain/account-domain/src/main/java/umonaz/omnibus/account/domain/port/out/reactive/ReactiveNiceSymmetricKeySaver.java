package umonaz.omnibus.account.domain.port.out.reactive;

import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.NiceSymmetricKey;

public interface ReactiveNiceSymmetricKeySaver {

    public Mono<NiceSymmetricKey> execute( NiceSymmetricKey niceSymmetricKey );
    
}
