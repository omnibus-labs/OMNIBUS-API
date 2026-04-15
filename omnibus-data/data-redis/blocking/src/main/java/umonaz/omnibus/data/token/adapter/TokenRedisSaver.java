package umonaz.omnibus.data.token.adapter;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.auth.domain.Token;
import umonaz.omnibus.auth.port.TokenSaver;
import umonaz.omnibus.data.annotation.Saver;
import umonaz.omnibus.data.token.repository.TokenRepository;

@Saver
@RequiredArgsConstructor
public class TokenRedisSaver implements TokenSaver {

    private final TokenRepository tokenRepository;

    @Override
    public Token execute(Token token) {
        return tokenRepository.save(token);
    }
}
