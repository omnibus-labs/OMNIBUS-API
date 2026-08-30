package umonaz.omnibus.api.postit.controller;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.support.LoginUserResolver;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@DisplayName("PostItController — 포스트잇 삭제")
class PostItDeleteControllerTest {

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

        // standalone MockMvc 는 리졸버를 자동 등록하지 않는다. 삭제는 @LoginToken, 보관은 @LoginUser 라 둘 다 넣는다.
        mockMvc = MockMvcBuilders.standaloneSetup(new PostItController(postitService))
                .setCustomArgumentResolvers(new LoginTokenResolver(), new LoginUserResolver(userLoader))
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
    @DisplayName("삭제는 로그인 사용자 ID 로 위임한다")
    void delete_delegatesWithLoginUserId() throws Exception {
        // 호출자 ID 는 경로가 아니라 인증 컨텍스트에서만 나온다. 여기가 바뀌면 남의 포스트잇을 지울 수 있는 변경이 된다.
        mockMvc.perform(delete("/api/postIt/{postItId}", postItId)).andExpect(status().isOk());

        verify(postitService).deletePostIt(postItId.toString(), loginUserId);
    }

    @Test
    @DisplayName("삭제 성공 시 안내 문구를 내려준다")
    void delete_returnsMessage() throws Exception {
        mockMvc.perform(delete("/api/postIt/{postItId}", postItId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("포스트잇을 삭제했어요."))
                .andExpect(jsonPath("$.error").isEmpty());
    }

    @Test
    @DisplayName("권한이 없거나 없는 포스트잇이면 postIt-001 로 400 을 반환한다")
    void delete_notFound_returns400() throws Exception {
        willThrow(new PostItNotFoundException("해당 포스트잇은 없습니다."))
                .given(postitService)
                .deletePostIt(postItId.toString(), loginUserId);

        mockMvc.perform(delete("/api/postIt/{postItId}", postItId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.errorCode").value("postIt-001"));
    }

    @Test
    @DisplayName("삭제와 보관은 같은 경로에서 메서드로 갈린다")
    void deleteAndArchive_routeSeparately() throws Exception {
        // DELETE /{postItId} 는 PATCH /archive/{postItId} 와 세그먼트 수가 달라 겹치지 않는다.
        mockMvc.perform(delete("/api/postIt/{postItId}", postItId)).andExpect(status().isOk());
        mockMvc.perform(patch("/api/postIt/archive/{postItId}", postItId)).andExpect(status().isOk());

        verify(postitService).deletePostIt(postItId.toString(), loginUserId);
        verify(postitService).archivePostIt(postItId.toString(), doorId.toString());
    }
}
