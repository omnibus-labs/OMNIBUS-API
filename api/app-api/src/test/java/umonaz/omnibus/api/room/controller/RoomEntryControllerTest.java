package umonaz.omnibus.api.room.controller;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.room.facade.RoomFacade;
import umonaz.omnibus.room.projection.RoomEntry;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.exception.UserNotFoundException;

@DisplayName("RoomEntryController")
class RoomEntryControllerTest {

    private MockMvc mockMvc;
    private RoomFacade roomFacade;
    private UUID loginUserId;
    private UUID targetUserId;

    @BeforeEach
    void setUp() {
        roomFacade = mock(RoomFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new RoomEntryController(roomFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        targetUserId = UUID.randomUUID();
        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("입장 가능하면 사유 없이 canEnter 만 내려준다")
    void respondsCanEnter() throws Exception {
        given(roomFacade.checkEntry(targetUserId, loginUserId)).willReturn(new RoomEntry(true, null));

        mockMvc.perform(get("/api/rooms/{targetUserId}/entry-eligibility", targetUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.canEnter").value(true))
                .andExpect(jsonPath("$.data.reasonCode").doesNotExist());
    }

    @Test
    @DisplayName("막히면 클라이언트가 문구를 고를 사유 코드를 함께 내려준다")
    void respondsReasonCode() throws Exception {
        given(roomFacade.checkEntry(targetUserId, loginUserId))
                .willReturn(new RoomEntry(false, "FORBIDDEN_NOT_INYEON"));

        mockMvc.perform(get("/api/rooms/{targetUserId}/entry-eligibility", targetUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.canEnter").value(false))
                .andExpect(jsonPath("$.data.reasonCode").value("FORBIDDEN_NOT_INYEON"));
    }

    @Test
    @DisplayName("대상은 경로에서, 뷰어는 로그인 사용자에서 온다")
    void passesTargetAndViewer() throws Exception {
        given(roomFacade.checkEntry(targetUserId, loginUserId)).willReturn(new RoomEntry(true, null));

        mockMvc.perform(get("/api/rooms/{targetUserId}/entry-eligibility", targetUserId));

        verify(roomFacade).checkEntry(targetUserId, loginUserId);
    }

    @Test
    @DisplayName("없는 사용자는 USER-003 으로 막는다")
    void rejectsUnknownUser() throws Exception {
        given(roomFacade.checkEntry(targetUserId, loginUserId)).willThrow(new UserNotFoundException());

        mockMvc.perform(get("/api/rooms/{targetUserId}/entry-eligibility", targetUserId))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.errorCode").value("USER-003"));
    }

    @Test
    @DisplayName("미인증 요청은 판정하지 않는다")
    void skipsCheckWhenUnauthenticated() throws Exception {
        SecurityContextHolder.clearContext();

        mockMvc.perform(get("/api/rooms/{targetUserId}/entry-eligibility", targetUserId));

        verifyNoInteractions(roomFacade);
    }
}
