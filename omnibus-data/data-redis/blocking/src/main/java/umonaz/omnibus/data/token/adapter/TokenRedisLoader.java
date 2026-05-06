package umonaz.omnibus.data.token.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.auth.domain.Token;
import umonaz.omnibus.auth.exception.AuthTokenNotFoundException;
import umonaz.omnibus.auth.port.TokenLoader;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.data.token.repository.TokenRepository;

import java.util.Optional;
import java.util.UUID;

@Loader
@RequiredArgsConstructor
public class TokenRedisLoader implements TokenLoader {

    private final TokenRepository tokenRepository;

    @Override
    public Token loadById( UUID id) {
        return tokenRepository.findById( id )
                              .orElseThrow(AuthTokenNotFoundException::new);
    }

    @Override
    public Optional<Token> loadByRefreshToken(String refreshToken) {
        return tokenRepository.findByRefreshToken(refreshToken);
    }

    @Override
    public Optional<Token> loadByUserId(UUID id) {
        return tokenRepository.findByUserId(id);
    }
}
