package umonaz.omnibus.data.token.repository;

import org.springframework.data.repository.CrudRepository;
import umonaz.omnibus.auth.domain.Token;

import java.util.Optional;
import java.util.UUID;

public interface TokenRepository extends CrudRepository<Token, UUID> {

    Optional<Token> findByRefreshToken(final String refreshToken );

    Optional<Token> findByUserId( final UUID id );
}
