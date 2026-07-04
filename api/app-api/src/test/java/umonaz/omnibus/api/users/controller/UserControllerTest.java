package umonaz.omnibus.api.users.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.doNothing;
import static org.mockito.BDDMockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.exception.UserNotInvalidException;
import umonaz.omnibus.users.facade.UserFacade;

@DisplayName("UserController")
class UserControllerTest {

    private MockMvc mockMvc;
    private UserFacade userFacade;
    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        userFacade = mock(UserFacade.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new UserController(userFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    @DisplayName("DELETE /api/users/me — 회원 탈퇴")
    class WithdrawUser {

        @Test
        @DisplayName("정상 탈퇴 시 200 반환 및 세션 무효화")
        void withdrawUser_success_returns200() throws Exception {
            doNothing().when(userFacade).withdrawUser(loginUserId);

            mockMvc.perform(delete("/api/users/me"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(userFacade).withdrawUser(loginUserId);
        }

        @Test
        @DisplayName("존재하지 않는 사용자 탈퇴 시 400 반환")
        void withdrawUser_userNotFound_returns400() throws Exception {
            doThrow(new UserNotInvalidException("등록된 사용자가 아닙니다."))
                    .when(userFacade).withdrawUser(any(UUID.class));

            mockMvc.perform(delete("/api/users/me"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USER-001"));
        }

        @Test
        @DisplayName("미인증 상태에서 탈퇴 시도 시 400 반환")
        void withdrawUser_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(delete("/api/users/me"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));
        }
    }
}
