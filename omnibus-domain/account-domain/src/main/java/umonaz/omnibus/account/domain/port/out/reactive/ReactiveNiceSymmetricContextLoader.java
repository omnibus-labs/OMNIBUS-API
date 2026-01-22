package umonaz.omnibus.account.domain.port.out.reactive;

import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;


public interface ReactiveNiceSymmetricContextLoader {

    public Mono<NiceSymmetricContext> loadById( final String tokenVersionId );

} 
