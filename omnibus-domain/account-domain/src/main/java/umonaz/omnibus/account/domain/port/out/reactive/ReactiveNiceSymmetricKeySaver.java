package umonaz.omnibus.account.domain.port.out.reactive;

import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricKey;

public interface ReactiveNiceSymmetricKeySaver {

    public Mono<Void> execute( final NiceSymmetricKey niceSymmetricKey );
    
}
