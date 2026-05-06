package umonaz.omnibus.service.nice.usecase;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.exception.AccountAuthenticationValidationFailedException;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;
import umonaz.omnibus.account.domain.port.in.HmacIntegrityService.VerifyHmac;
import umonaz.omnibus.account.domain.port.in.nice.NiceVerificationService;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.service.crypto.NiceHmacIntegrityService;

@UseCase
@RequiredArgsConstructor
public class NiceVerificationUseCase implements NiceVerificationService {

    private final NiceHmacIntegrityService niceHmacIntegrityService;

    @Override
    public Mono<Void> verify(NiceSymmetricContext niceSymmetricContext, NiceCallbackCommand niceCallbackCommand) {
        if ( niceHmacIntegrityService.verifyHmac( VerifyHmac.of( niceSymmetricContext, niceCallbackCommand) ) ) {
            return Mono.empty();
        }
        return Mono.error( new AccountAuthenticationValidationFailedException() );
    }

    @Override
    public Mono<Void> verify(NiceSymmetricContext niceSymmetricContext, final String requestNo ) {
        if ( niceSymmetricContext.requestNo().equals( requestNo ) ) {
            return Mono.empty();
        }
        return Mono.error( new AccountAuthenticationValidationFailedException() );
    }

}
