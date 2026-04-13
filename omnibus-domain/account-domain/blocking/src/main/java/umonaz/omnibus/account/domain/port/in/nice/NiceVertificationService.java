package umonaz.omnibus.account.domain.port.in.nice;

import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;
import umonaz.omnibus.account.domain.model.symmetric.NiceSymmetricContext;

public interface NiceVertificationService {

    public void verify( final NiceSymmetricContext niceSymmetricContext, final NiceCallbackCommand niceCallbackCommand );

    public void verify( final NiceSymmetricContext niceSymmetricContext, final String requestNo);
} 
