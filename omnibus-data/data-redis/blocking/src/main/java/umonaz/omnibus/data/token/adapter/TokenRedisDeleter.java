package umonaz.omnibus.data.token.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.auth.port.TokenDeleter;
import umonaz.omnibus.data.annotation.Deleter;
import umonaz.omnibus.data.token.repository.TokenRepository;

import java.util.UUID;

@Deleter
@RequiredArgsConstructor
public class TokenRedisDeleter implements TokenDeleter {

    private final TokenRepository tokenRepository;

    @Transactional
    @Override
    public void deleteById(UUID id) {
        tokenRepository.deleteById( id );
    }
}
