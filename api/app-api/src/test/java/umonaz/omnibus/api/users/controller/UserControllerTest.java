package umonaz.omnibus.api.users.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.doNothing;
import static org.mockito.BDDMockito.doThrow;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.domain.model.entity.Users;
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
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userFacade))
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
    @DisplayName("POST /api/users/me/onboard — 온보딩")
    class EnrollUser {

        @Test
        @DisplayName("신규 사용자 온보딩 성공 시 200과 doorId/roomId 반환")
        void enrollUser_success_returns200() throws Exception {
            UUID doorId = UUID.randomUUID();
            UUID roomId = UUID.randomUUID();
            Door door = Door.builder().id(doorId).build();
            Room room = Room.builder().id(roomId).build();
            Users enrolledUser =
                    Users.builder().id(loginUserId).door(door).room(room).build();
            given(userFacade.enrollUser(loginUserId)).willReturn(enrolledUser);

            mockMvc.perform(post("/api/users/me/onboard"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.userId").value(loginUserId.toString()))
                    .andExpect(jsonPath("$.data.doorId").value(doorId.toString()))
                    .andExpect(jsonPath("$.data.roomId").value(roomId.toString()));

            verify(userFacade).enrollUser(loginUserId);
        }

        @Test
        @DisplayName("존재하지 않는 사용자 온보딩 시 400 반환")
        void enrollUser_userNotFound_returns400() throws Exception {
            given(userFacade.enrollUser(any(UUID.class))).willThrow(new UserNotInvalidException("등록된 사용자가 아닙니다."));

            mockMvc.perform(post("/api/users/me/onboard"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USER-001"));
        }

        @Test
        @DisplayName("미인증 상태에서 온보딩 시도 시 400 반환")
        void enrollUser_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(post("/api/users/me/onboard"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/users/me — 회원 탈퇴")
    class WithdrawUser {

        @Test
        @DisplayName("정상 탈퇴 시 200 반환 및 세션 무효화")
        void withdrawUser_success_returns200() throws Exception {
            doNothing().when(userFacade).withdrawUser(loginUserId);

            mockMvc.perform(delete("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"reasonCode\": \"LOW_USAGE\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(userFacade).withdrawUser(loginUserId);
        }

        @Test
        @DisplayName("존재하지 않는 사용자 탈퇴 시 400 반환")
        void withdrawUser_userNotFound_returns400() throws Exception {
            doThrow(new UserNotInvalidException("등록된 사용자가 아닙니다."))
                    .when(userFacade)
                    .withdrawUser(any(UUID.class));

            mockMvc.perform(delete("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"reasonCode\": \"LOW_USAGE\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USER-001"));
        }

        @Test
        @DisplayName("미인증 상태에서 탈퇴 시도 시 400 반환")
        void withdrawUser_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(delete("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"reasonCode\": \"LOW_USAGE\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));
        }

        @Test
        @DisplayName("탈퇴 사유 누락 시 400 반환")
        void withdrawUser_reasonCodeMissing_returns400() throws Exception {
            mockMvc.perform(delete("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("기타 사유 선택 시 상세 사유 미입력이면 400 반환")
        void withdrawUser_otherReasonWithoutDetail_returns400() throws Exception {
            mockMvc.perform(delete("/api/users/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"reasonCode\": \"OTHER\"}"))
                    .andExpect(status().isBadRequest());
        }
    }
}
