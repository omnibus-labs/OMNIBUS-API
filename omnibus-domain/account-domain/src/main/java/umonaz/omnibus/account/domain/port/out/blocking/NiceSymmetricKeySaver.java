package umonaz.omnibus.account.domain.port.out.blocking;

import umonaz.omnibus.account.domain.model.NiceSymmetricKey;

public interface NiceSymmetricKeySaver {

    public NiceSymmetricKey execute( NiceSymmetricKey niceSymmetricKey );
    
}
