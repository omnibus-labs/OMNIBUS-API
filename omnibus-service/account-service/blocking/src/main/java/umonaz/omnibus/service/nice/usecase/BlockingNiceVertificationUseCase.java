package umonaz.omnibus.service.nice.usecase;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;
import umonaz.omnibus.account.domain.port.in.HmacIntegrityService.VerifyHmac;
import umonaz.omnibus.account.domain.port.in.nice.NiceVertificationService;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.service.crypto.BlockingNiceHmacIntegrityService;

@UseCase
@RequiredArgsConstructor
public class BlockingNiceVertificationUseCase implements NiceVertificationService {

    private final BlockingNiceHmacIntegrityService blockingNiceHmacIntegrityService;

    @Override
    public Mono<Void> verify(NiceSymmetricContext niceSymmetricContext, NiceCallbackCommand niceCallbackCommand) {
        if (blockingNiceHmacIntegrityService.verifyHmac(VerifyHmac.of(niceSymmetricContext, niceCallbackCommand))) {
            return Mono.empty();
        }
        return Mono.error(new IllegalArgumentException("HMAC verification failed"));
    }

    @Override
    public Mono<Void> verify(NiceSymmetricContext niceSymmetricContext, String requestNo) {
        if (niceSymmetricContext.requestNo().equals(requestNo)) {
            return Mono.empty();
        }
        return Mono.error(new IllegalArgumentException("RequestNo verification failed"));
    }
}
