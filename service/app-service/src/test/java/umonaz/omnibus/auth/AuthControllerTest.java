package umonaz.omnibus.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.service.UserCredentialService;
import umonaz.omnibus.support.LoginTokenResolver;

@DisplayName("AuthController")
class AuthControllerTest {

    private MockMvc mockMvc;
    private UserCredentialService userCredentialService;
    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        userCredentialService = mock(UserCredentialService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(userCredentialService))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "refreshToken");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    @DisplayName("POST /api/auth/logout — 로그아웃")
    class Logout {

        @Test
        @DisplayName("정상 로그아웃 시 200 반환, refresh token 삭제 및 세션 무효화")
        void logout_success_returns200() throws Exception {
            doNothing().when(userCredentialService).logout(loginUserId);
            MockHttpSession session = new MockHttpSession();

            mockMvc.perform(post("/api/auth/logout").session(session))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(userCredentialService).logout(loginUserId);
            assertThat(session.isInvalid()).isTrue();
            assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        }

        @Test
        @DisplayName("세션이 없는 요청도 예외 없이 200 반환")
        void logout_withoutSession_returns200() throws Exception {
            doNothing().when(userCredentialService).logout(loginUserId);

            mockMvc.perform(post("/api/auth/logout"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(userCredentialService).logout(loginUserId);
        }

        @Test
        @DisplayName("미인증 상태에서 로그아웃 시도 시 400 반환")
        void logout_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(post("/api/auth/logout"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));

            verify(userCredentialService, never()).logout(any(UUID.class));
        }
    }
}
