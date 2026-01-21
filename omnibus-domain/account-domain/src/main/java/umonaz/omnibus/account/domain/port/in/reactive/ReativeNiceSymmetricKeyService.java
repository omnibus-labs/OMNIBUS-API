package umonaz.omnibus.account.domain.port.in.reactive;

import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricKey;

public interface ReativeNiceSymmetricKeyService {

    public Mono<Void> createSymmetricKey( NiceSymmetricKey niceSymmetricKey );
    
}
