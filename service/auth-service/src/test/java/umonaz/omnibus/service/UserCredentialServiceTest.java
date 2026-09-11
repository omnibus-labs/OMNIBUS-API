package umonaz.omnibus.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import umonaz.omnibus.auth.domain.Token;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.auth.port.TokenDeleter;
import umonaz.omnibus.auth.port.TokenLoader;
import umonaz.omnibus.auth.port.TokenSaver;
import umonaz.omnibus.device.port.out.DeviceTokenDeleter;
import umonaz.omnibus.users.domain.model.constant.Role;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.LastLoginRecorder;
import umonaz.omnibus.users.port.out.UserLoader;

@DisplayName("UserCredentialService")
class UserCredentialServiceTest {

    private TokenLoader tokenLoader;
    private TokenDeleter tokenDeleter;
    private TokenSaver tokenSaver;
    private UserLoader userLoader;
    private LastLoginRecorder lastLoginRecorder;
    private DeviceTokenDeleter deviceTokenDeleter;
    private UserCredentialService userCredentialService;

    @BeforeEach
    void setUp() {
        tokenLoader = mock(TokenLoader.class);
        tokenDeleter = mock(TokenDeleter.class);
        tokenSaver = mock(TokenSaver.class);
        userLoader = mock(UserLoader.class);
        lastLoginRecorder = mock(LastLoginRecorder.class);
        deviceTokenDeleter = mock(DeviceTokenDeleter.class);
        userCredentialService = new UserCredentialService(
                userLoader,
                tokenLoader,
                tokenSaver,
                tokenDeleter,
                mock(SecurityContextRepository.class),
                lastLoginRecorder,
                deviceTokenDeleter);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    @DisplayName("마지막 접속 시각 기록")
    class LastLogin {

        @Test
        @DisplayName("로그인에 성공하면 접속 시각을 남긴다 — 전단지 부착 배치의 유일한 기준이다")
        void issueToken_기록한다() {
            UUID userId = UUID.randomUUID();
            givenAuthenticated(userId);
            given(tokenLoader.loadByUserId(userId)).willReturn(Optional.empty());

            userCredentialService.issueToken(
                    userId.toString(), "refreshToken", requestWithSession(), new MockHttpServletResponse());

            ArgumentCaptor<LocalDateTime> captor = ArgumentCaptor.forClass(LocalDateTime.class);
            verify(lastLoginRecorder).record(eq(userId), captor.capture());
            org.assertj.core.api.Assertions.assertThat(captor.getValue()).isNotNull();
        }

        @Test
        @DisplayName("토큰 재발급(자동 로그인)도 접속으로 본다")
        void reissueToken_기록한다() {
            UUID userId = UUID.randomUUID();
            Users user = Users.builder().id(userId).role(Role.USER).build();
            Token token = Token.builder()
                    .id(UUID.randomUUID())
                    .userId(userId)
                    .refreshToken("refreshToken")
                    .sessionId("sessionId")
                    .build();
            given(tokenLoader.loadByRefreshToken("refreshToken")).willReturn(Optional.of(token));
            given(userLoader.loadById(userId)).willReturn(user);

            userCredentialService.reissueToken("refreshToken", requestWithSession(), new MockHttpServletResponse());

            verify(lastLoginRecorder).record(eq(userId), any(LocalDateTime.class));
        }

        @Test
        @DisplayName("로그아웃은 접속이 아니다 — 자리를 비운 시점이 뒤로 밀리면 안 된다")
        void logout_기록하지_않는다() {
            UUID userId = UUID.randomUUID();
            given(tokenLoader.loadByUserId(userId)).willReturn(Optional.empty());

            userCredentialService.logout(userId);

            verify(lastLoginRecorder, never()).record(any(), any());
        }

        private void givenAuthenticated(final UUID userId) {
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(NiceAuthenticationToken.of(List.of(), userId, "refreshToken"));
            SecurityContextHolder.setContext(context);
        }

        private MockHttpServletRequest requestWithSession() {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.getSession(true);
            return request;
        }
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

        /**
         * 로그아웃은 refresh token 을 지워 전 기기를 한꺼번에 내보낸다. 토큰이 남으면 로그아웃한 기기의 잠금화면에 그 계정의
         * 알림이 계속 뜬다.
         */
        @Test
        @DisplayName("사용자의 기기 FCM 토큰을 전부 지운다 — 로그아웃한 기기로 알림이 가지 않게")
        void logout_deletesDeviceTokens() {
            UUID userId = UUID.randomUUID();
            given(tokenLoader.loadByUserId(userId)).willReturn(Optional.empty());

            userCredentialService.logout(userId);

            verify(deviceTokenDeleter).deleteAllByUserId(userId);
        }
    }

    @Nested
    @DisplayName("reissueToken — 리프레시 토큰 회전")
    class RefreshTokenRotation {

        private MockHttpServletRequest requestWithSession() {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.getSession(true);
            return request;
        }

        private Token storedToken(final UUID userId, final String refreshToken) {
            return Token.builder()
                    .id(UUID.randomUUID())
                    .userId(userId)
                    .refreshToken(refreshToken)
                    .sessionId("sessionId")
                    .build();
        }

        private Token reissueWith(final String refreshToken) {
            UUID userId = UUID.randomUUID();
            given(tokenLoader.loadByRefreshToken(refreshToken))
                    .willReturn(Optional.of(storedToken(userId, refreshToken)));
            given(userLoader.loadById(userId))
                    .willReturn(Users.builder().id(userId).role(Role.USER).build());

            userCredentialService.reissueToken(refreshToken, requestWithSession(), new MockHttpServletResponse());

            ArgumentCaptor<Token> captor = ArgumentCaptor.forClass(Token.class);
            verify(tokenSaver).execute(captor.capture());
            return captor.getValue();
        }

        /**
         * 회전하지 않으면 한 번 새어 나간 토큰이 Redis TTL 30일 내내 유효하다.
         *
         * <p>여기가 깨지면 유출된 토큰을 무효화할 계기가 사라진다.
         */
        @Test
        @DisplayName("저장되는 토큰이 요청에 쓴 토큰과 다르다")
        void reissue_rotatesStoredToken() {
            Token saved = reissueWith("old-refresh-token");

            org.assertj.core.api.Assertions.assertThat(saved.getRefreshToken()).isNotEqualTo("old-refresh-token");
            org.assertj.core.api.Assertions.assertThat(saved.getRefreshToken()).isNotBlank();
        }

        /** 같은 행을 갱신해야 {@code @Indexed} 인 refreshToken 의 옛 인덱스가 함께 지워진다. */
        @Test
        @DisplayName("같은 Token id 를 그대로 써서 이전 토큰의 인덱스가 지워지게 한다")
        void reissue_keepsTokenId() {
            UUID userId = UUID.randomUUID();
            Token existing = storedToken(userId, "old-refresh-token");
            given(tokenLoader.loadByRefreshToken("old-refresh-token")).willReturn(Optional.of(existing));
            given(userLoader.loadById(userId))
                    .willReturn(Users.builder().id(userId).role(Role.USER).build());

            userCredentialService.reissueToken(
                    "old-refresh-token", requestWithSession(), new MockHttpServletResponse());

            ArgumentCaptor<Token> captor = ArgumentCaptor.forClass(Token.class);
            verify(tokenSaver).execute(captor.capture());
            org.assertj.core.api.Assertions.assertThat(captor.getValue().getId())
                    .isEqualTo(existing.getId());
        }

        @Test
        @DisplayName("재발급마다 새 값이 나온다")
        void reissue_producesDistinctTokens() {
            givenReissuable("token-a");
            givenReissuable("token-b");

            userCredentialService.reissueToken("token-a", requestWithSession(), new MockHttpServletResponse());
            userCredentialService.reissueToken("token-b", requestWithSession(), new MockHttpServletResponse());

            ArgumentCaptor<Token> captor = ArgumentCaptor.forClass(Token.class);
            verify(tokenSaver, times(2)).execute(captor.capture());
            org.assertj.core.api.Assertions.assertThat(captor.getAllValues())
                    .extracting(Token::getRefreshToken)
                    .doesNotHaveDuplicates();
        }

        private void givenReissuable(final String refreshToken) {
            UUID userId = UUID.randomUUID();
            given(tokenLoader.loadByRefreshToken(refreshToken))
                    .willReturn(Optional.of(storedToken(userId, refreshToken)));
            given(userLoader.loadById(userId))
                    .willReturn(Users.builder().id(userId).role(Role.USER).build());
        }
    }
}
