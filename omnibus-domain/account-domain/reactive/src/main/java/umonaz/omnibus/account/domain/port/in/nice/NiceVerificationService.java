package umonaz.omnibus.account.domain.port.in.nice;

import reactor.core.publisher.Mono;
import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;

public interface NiceVerificationService {

    public Mono<Void> verify(
            final NiceSymmetricContext niceSymmetricContext, final NiceCallbackCommand niceCallbackCommand);

    public Mono<Void> verify(final NiceSymmetricContext niceSymmetricContext, final String requestNo);
}
