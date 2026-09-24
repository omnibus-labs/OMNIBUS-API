package umonaz.omnibus.api.postit.controller;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.exception.PostItNotFoundException;
import umonaz.omnibus.postit.service.PostItService;
import umonaz.omnibus.support.LoginUserResolver;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@DisplayName("PostItController — 포스트잇 보관/보관 해제")
class PostItArchiveControllerTest {

    private MockMvc mockMvc;
    private PostItService postitService;

    private UUID loginUserId;
    private UUID doorId;
    private UUID postItId;

    @BeforeEach
    void setUp() {
        postitService = mock(PostItService.class);
        UserLoader userLoader = mock(UserLoader.class);

        loginUserId = UUID.randomUUID();
        doorId = UUID.randomUUID();
        postItId = UUID.randomUUID();

        given(userLoader.loadWithDoorById(loginUserId))
                .willReturn(Users.builder()
                        .id(loginUserId)
                        .door(Door.builder().id(doorId).build())
                        .build());

        // @LoginUser 는 LoginUserResolver 가 채운다. standalone MockMvc 는 리졸버를 자동 등록하지 않아 직접 넣는다.
        mockMvc = MockMvcBuilders.standaloneSetup(new PostItController(postitService))
                .setCustomArgumentResolvers(new LoginUserResolver(userLoader))
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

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
    @DisplayName("보관 해제는 로그인 사용자의 문 ID 로 위임한다")
    void unarchive_delegatesWithLoginUserDoorId() throws Exception {
        // 경로에 문 ID 가 없다. 클라이언트가 보낸 값이 아니라 로그인 사용자의 문으로만 범위가 좁혀져야 한다.
        mockMvc.perform(patch("/api/postIt/unarchive/{postItId}", postItId)).andExpect(status().isOk());

        verify(postitService).unarchivePostIt(postItId.toString(), doorId.toString());
    }

    @Test
    @DisplayName("보관 해제 성공 시 안내 문구를 내려준다")
    void unarchive_returnsMessage() throws Exception {
        mockMvc.perform(patch("/api/postIt/unarchive/{postItId}", postItId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("해당 포스트잇 보관이 해제되었어요."))
                .andExpect(jsonPath("$.error").isEmpty());
    }

    @Test
    @DisplayName("내 문에 없는 포스트잇을 해제하면 postIt-001 로 400 을 반환한다")
    void unarchive_notFound_returns400() throws Exception {
        willThrow(new PostItNotFoundException("해당 포스트잇은 없습니다."))
                .given(postitService)
                .unarchivePostIt(postItId.toString(), doorId.toString());

        mockMvc.perform(patch("/api/postIt/unarchive/{postItId}", postItId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.errorCode").value("postIt-001"));
    }

    @Test
    @DisplayName("보관 경로는 보관 해제 경로와 서로 다른 호출로 갈린다")
    void archiveAndUnarchive_routeSeparately() throws Exception {
        mockMvc.perform(patch("/api/postIt/archive/{postItId}", postItId)).andExpect(status().isOk());
        mockMvc.perform(patch("/api/postIt/unarchive/{postItId}", postItId)).andExpect(status().isOk());

        verify(postitService).archivePostIt(postItId.toString(), doorId.toString());
        verify(postitService).unarchivePostIt(postItId.toString(), doorId.toString());
    }
}
