package umonaz.omnibus.auth.port;

import umonaz.omnibus.auth.domain.Token;

import java.util.Optional;
import java.util.UUID;

public interface TokenLoader {

    Token loadById( final UUID id );

    Optional<Token> loadByRefreshToken(final String refreshToken );

    Optional<Token> loadByUserId( final UUID id );
}
