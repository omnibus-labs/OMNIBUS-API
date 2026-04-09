package umonaz.omnibus.service.blocking;

import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;

public interface NiceAccountServiceBlocking {

    void authenticate(NiceCallbackCommand niceCallbackCommand);
}
