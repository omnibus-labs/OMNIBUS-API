package umonaz.omnibus.account.domain.service;

import umonaz.omnibus.account.domain.model.command.NiceCallbackCommand;

public interface NiceAccountService {

    //회원가입 및 인증 처리
    public void authenticate( final NiceCallbackCommand niceCallbackCommand );

}
