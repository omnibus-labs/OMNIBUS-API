package umonaz.omnibus.auth.port;

import umonaz.omnibus.auth.domain.Token;

public interface TokenSaver {

    Token execute( final Token token );

}
