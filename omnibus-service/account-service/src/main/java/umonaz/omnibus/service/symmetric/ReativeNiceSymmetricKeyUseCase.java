package umonaz.omnibus.service.symmetric;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricKey;
import umonaz.omnibus.account.domain.port.in.reactive.ReativeNiceSymmetricKeyService;
import umonaz.omnibus.account.domain.port.out.reactive.ReactiveNiceSymmetricKeySaver;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class ReativeNiceSymmetricKeyUseCase implements ReativeNiceSymmetricKeyService {

    private final ReactiveNiceSymmetricKeySaver reactiveNiceSymmetricKeySaver;

    @Override
    public Mono<Void> createSymmetricKey( NiceSymmetricKey niceSymmetricKey ) {
        return reactiveNiceSymmetricKeySaver.execute( niceSymmetricKey );
    }
}
