package umonaz.omnibus.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.web.context.SecurityContextRepository;
import umonaz.omnibus.auth.domain.Token;
import umonaz.omnibus.auth.port.TokenDeleter;
import umonaz.omnibus.auth.port.TokenLoader;
import umonaz.omnibus.auth.port.TokenSaver;
import umonaz.omnibus.users.port.out.UserLoader;

@DisplayName("UserCredentialService")
class UserCredentialServiceTest {

    private TokenLoader tokenLoader;
    private TokenDeleter tokenDeleter;
    private UserCredentialService userCredentialService;

    @BeforeEach
    void setUp() {
        tokenLoader = mock(TokenLoader.class);
        tokenDeleter = mock(TokenDeleter.class);
        userCredentialService = new UserCredentialService(
                mock(UserLoader.class),
                tokenLoader,
                mock(TokenSaver.class),
                tokenDeleter,
                mock(SecurityContextRepository.class));
    }

    @Nested
    @DisplayName("logout — 로그아웃")
    class Logout {

        @Test
        @DisplayName("저장된 refresh token 이 있으면 해당 토큰을 삭제한다")
        void logout_tokenExists_deletesToken() {
            UUID userId = UUID.randomUUID();
            UUID tokenId = UUID.randomUUID();
            Token token = Token.builder()
                    .id(tokenId)
                    .userId(userId)
                    .refreshToken("refreshToken")
                    .sessionId("sessionId")
                    .build();
            given(tokenLoader.loadByUserId(userId)).willReturn(Optional.of(token));

            userCredentialService.logout(userId);

            verify(tokenDeleter).deleteById(tokenId);
        }

        @Test
        @DisplayName("저장된 refresh token 이 없으면 아무것도 삭제하지 않는다")
        void logout_tokenNotExists_doesNothing() {
            UUID userId = UUID.randomUUID();
            given(tokenLoader.loadByUserId(userId)).willReturn(Optional.empty());

            userCredentialService.logout(userId);

            verify(tokenDeleter, never()).deleteById(any(UUID.class));
        }
    }
}
