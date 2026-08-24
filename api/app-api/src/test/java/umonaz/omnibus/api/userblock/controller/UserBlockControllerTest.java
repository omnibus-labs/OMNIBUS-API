package umonaz.omnibus.api.userblock.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.userblock.exception.SelfUserBlockException;
import umonaz.omnibus.userblock.facade.UserBlockFacade;
import umonaz.omnibus.userblock.projection.BlockedUser;
import umonaz.omnibus.users.exception.UserNotFoundException;

@DisplayName("UserBlockController")
class UserBlockControllerTest {

    private MockMvc mockMvc;
    private UserBlockFacade userBlockFacade;
    private UUID loginUserId;
    private UUID blockedUserId;

    @BeforeEach
    void setUp() {
        userBlockFacade = mock(UserBlockFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserBlockController(userBlockFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        blockedUserId = UUID.randomUUID();
        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private String blockRequestBody(final String targetUserId) {
        return "{\"blockedUserId\":\"" + targetUserId + "\"}";
    }

    @Nested
    @DisplayName("차단 목록 조회")
    class FindBlockedUsers {

        @Test
        @DisplayName("차단한 사용자를 이름·고유번호·프로필 이미지와 함께 내려준다")
        void respondsBlockedUsers() throws Exception {
            given(userBlockFacade.findBlockedUsers(loginUserId))
                    .willReturn(List.of(new BlockedUser(
                            blockedUserId, "김차단", "APPLE-0042", "http://localhost:8808/api/asset/abc123")));

            mockMvc.perform(get("/api/users/me/blocks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data[0].userId").value(blockedUserId.toString()))
                    .andExpect(jsonPath("$.data[0].name").value("김차단"))
                    .andExpect(jsonPath("$.data[0].userCode").value("APPLE-0042"))
                    .andExpect(jsonPath("$.data[0].profileImageUrl").value("http://localhost:8808/api/asset/abc123"));
        }

        @Test
        @DisplayName("차단한 사람이 없으면 빈 목록을 내려준다")
        void respondsEmptyList() throws Exception {
            given(userBlockFacade.findBlockedUsers(loginUserId)).willReturn(List.of());

            mockMvc.perform(get("/api/users/me/blocks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").isEmpty());
        }

        @Test
        @DisplayName("미인증 요청은 조회하지 않는다")
        void skipsWhenUnauthenticated() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(get("/api/users/me/blocks"));

            verifyNoInteractions(userBlockFacade);
        }
    }

    @Nested
    @DisplayName("사용자 차단")
    class BlockUser {

        @Test
        @DisplayName("차단한 사용자를 응답으로 돌려준다")
        void respondsBlockedUser() throws Exception {
            given(userBlockFacade.block(loginUserId, blockedUserId))
                    .willReturn(new BlockedUser(blockedUserId, "김차단", "APPLE-0042", null));

            mockMvc.perform(post("/api/users/me/blocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(blockRequestBody(blockedUserId.toString())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.userId").value(blockedUserId.toString()))
                    .andExpect(jsonPath("$.data.profileImageUrl").doesNotExist());

            verify(userBlockFacade).block(loginUserId, blockedUserId);
        }

        @Test
        @DisplayName("본인 차단은 USER-BLOCK-002 로 막는다")
        void rejectsSelfBlock() throws Exception {
            given(userBlockFacade.block(any(), any())).willThrow(new SelfUserBlockException());

            mockMvc.perform(post("/api/users/me/blocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(blockRequestBody(loginUserId.toString())))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USER-BLOCK-002"));
        }

        @Test
        @DisplayName("없는 사용자는 USER-003 으로 막는다")
        void rejectsUnknownUser() throws Exception {
            given(userBlockFacade.block(loginUserId, blockedUserId)).willThrow(new UserNotFoundException());

            mockMvc.perform(post("/api/users/me/blocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(blockRequestBody(blockedUserId.toString())))
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USER-003"));
        }

        @Test
        @DisplayName("UUID 가 아닌 대상은 차단하지 않는다")
        void rejectsMalformedTargetId() throws Exception {
            mockMvc.perform(post("/api/users/me/blocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(blockRequestBody("not-a-uuid")))
                    .andExpect(status().isBadRequest());

            verify(userBlockFacade, never()).block(any(), any());
        }

        @Test
        @DisplayName("대상이 빠진 요청은 차단하지 않는다")
        void rejectsMissingTargetId() throws Exception {
            mockMvc.perform(post("/api/users/me/blocks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());

            verify(userBlockFacade, never()).block(any(), any());
        }
    }

    @Nested
    @DisplayName("차단 해제")
    class UnblockUser {

        @Test
        @DisplayName("경로의 사용자를 로그인 사용자의 차단 목록에서 푼다")
        void unblocks() throws Exception {
            mockMvc.perform(delete("/api/users/me/blocks/{blockedUserId}", blockedUserId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            verify(userBlockFacade).unblock(loginUserId, blockedUserId);
        }

        @Test
        @DisplayName("UUID 가 아닌 경로는 해제하지 않는다")
        void rejectsMalformedPath() throws Exception {
            mockMvc.perform(delete("/api/users/me/blocks/{blockedUserId}", "not-a-uuid"));

            verify(userBlockFacade, never()).unblock(any(), any());
        }
    }
}
