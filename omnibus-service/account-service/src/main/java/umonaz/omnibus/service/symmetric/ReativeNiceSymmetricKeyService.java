package umonaz.omnibus.service.symmetric;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.NiceSymmetricKey;
import umonaz.omnibus.account.domain.port.out.reactive.ReactiveNiceSymmetricKeySaver;

@Service
@RequiredArgsConstructor
public class ReativeNiceSymmetricKeyUseCase {

    private final ReactiveNiceSymmetricKeySaver reactiveNiceSymmetricKeySaver;

    public Mono<NiceSymmetricKey> createSymmetricKey( NiceSymmetricKey niceSymmetricKey ) {
        return reactiveNiceSymmetricKeySaver.execute( niceSymmetricKey );
    }
}
