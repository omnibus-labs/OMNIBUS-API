package umonaz.omnibus.auth.port;

import java.util.Optional;
import java.util.UUID;
import umonaz.omnibus.auth.domain.Token;

public interface TokenLoader {

    Token loadById(final UUID id);

    Optional<Token> loadByRefreshToken(final String refreshToken);

    Optional<Token> loadByUserId(final UUID id);
}
