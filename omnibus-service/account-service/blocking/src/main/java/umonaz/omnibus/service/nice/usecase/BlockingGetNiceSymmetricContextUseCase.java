package umonaz.omnibus.service.nice.usecase;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;
import umonaz.omnibus.account.domain.port.in.nice.GetNiceSymmetricContextService;
import umonaz.omnibus.account.domain.port.out.reactive.ReactiveNiceSymmetricContextLoader;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class BlockingGetNiceSymmetricContextUseCase implements GetNiceSymmetricContextService {

    private final ReactiveNiceSymmetricContextLoader reactiveNiceSymmetricContextLoader;

    @Override
    public Mono<NiceSymmetricContext> execute(String tokenVersionId) {
        return reactiveNiceSymmetricContextLoader.loadById(tokenVersionId);
    }
}
