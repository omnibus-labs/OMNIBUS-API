package umonaz.omnibus.api.postit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.postit.exception.PostItNotFoundException;
import umonaz.omnibus.postit.exception.PostItOwnerCanEditPositionOnlyException;
import umonaz.omnibus.postit.exception.PostItPositionEditForbiddenException;
import umonaz.omnibus.postit.service.PostItService;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.domain.model.entity.Users;

@DisplayName("PostItController — 포스트잇 수정(PATCH)")
class PostItPatchControllerTest {

    private MockMvc mockMvc;
    private PostItService postitService;

    private UUID loginUserId;
    private UUID postItId;

    @BeforeEach
    void setUp() {
        postitService = mock(PostItService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new PostItController(postitService))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        postItId = UUID.randomUUID();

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
    @DisplayName("문 주인 — 위치만 수정")
    class DoorOwner {

        @Test
        @DisplayName("positionRequest 만 보내면 갱신된 좌표가 응답에 담긴다")
        void 위치만_수정() throws Exception {
            given(postitService.patchPostIt(eq(postItId.toString()), eq(loginUserId), any()))
                    .willReturn(storedPostIt(0.42, 0.18));

            mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"positionRequest\":{\"dx\":0.42,\"dy\":0.18}}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.position.dx").value(0.42))
                    .andExpect(jsonPath("$.data.position.dy").value(0.18));
        }

        @Test
        @DisplayName("위치만 담긴 명령이 서비스로 넘어간다 — 다른 필드는 비어 있다")
        void 명령에_위치만_담긴다() throws Exception {
            given(postitService.patchPostIt(any(), any(), any())).willReturn(storedPostIt(0.42, 0.18));

            mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"positionRequest\":{\"dx\":0.42,\"dy\":0.18}}"))
                    .andExpect(status().isOk());

            PostItCommand command = capturedCommand();
            assertThat(command.hasPosition()).isTrue();
            assertThat(command.hasFieldsOtherThanPosition()).isFalse();
            assertThat(command.positionParam().dx()).isEqualTo(0.42);
        }

        @Test
        @DisplayName("위치 외 필드를 함께 보내면 postIt-007(403)")
        void 위치외_필드_403() throws Exception {
            willThrow(new PostItOwnerCanEditPositionOnlyException())
                    .given(postitService)
                    .patchPostIt(any(), any(), any());

            mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"positionRequest\":{\"dx\":0.42,\"dy\":0.18},\"message\":\"남의 글\"}"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("postIt-007"));
        }
    }

    @Nested
    @DisplayName("작성자 — 위치 외 필드 수정")
    class Author {

        @Test
        @DisplayName("positionRequest 없이 내용만 보내도 500 이 아니다")
        void 위치없는_요청_정상처리() throws Exception {
            // 예전에는 PostItsRequest.toCommand() 가 positionRequest 를 그대로 역참조해 500 이 났다.
            given(postitService.patchPostIt(any(), any(), any())).willReturn(storedPostIt(0.1, 0.2));

            mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"message\":\"고친 내용\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.content").value("원본 내용"));

            PostItCommand command = capturedCommand();
            assertThat(command.hasPosition()).isFalse();
            assertThat(command.message()).isEqualTo("고친 내용");
        }

        @Test
        @DisplayName("공개 범위만 보내도 위치 없이 처리된다")
        void 공개범위만_수정() throws Exception {
            given(postitService.patchPostIt(any(), any(), any())).willReturn(storedPostIt(0.1, 0.2));

            mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"visibleToPublic\":false}"))
                    .andExpect(status().isOk());

            assertThat(capturedCommand().hasPosition()).isFalse();
            assertThat(capturedCommand().visibleToPublic()).isFalse();
        }

        @Test
        @DisplayName("위치를 옮기려 하면 postIt-006(403)")
        void 위치_수정_403() throws Exception {
            willThrow(new PostItPositionEditForbiddenException())
                    .given(postitService)
                    .patchPostIt(any(), any(), any());

            mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"positionRequest\":{\"dx\":0.42,\"dy\":0.18}}"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.error.errorCode").value("postIt-006"));
        }
    }

    @Test
    @DisplayName("제3자는 postIt-001 — 존재 여부를 드러내지 않는다")
    void 제3자_postIt001() throws Exception {
        willThrow(new PostItNotFoundException("해당 포스트잇은 없습니다."))
                .given(postitService)
                .patchPostIt(any(), any(), any());

        mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"positionRequest\":{\"dx\":0.42,\"dy\":0.18}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.errorCode").value("postIt-001"));
    }

    @Nested
    @DisplayName("좌표 범위 검증")
    class PositionBounds {

        @Test
        @DisplayName("dx 가 상한을 넘으면 400 — 문 밖으로 나간 포스트잇은 되돌릴 수 없다")
        void dx_범위초과_400() throws Exception {
            mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"positionRequest\":{\"dx\":1.5,\"dy\":0.2}}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(postitService);
        }

        @Test
        @DisplayName("음수 dy 도 400")
        void dy_음수_400() throws Exception {
            mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"positionRequest\":{\"dx\":0.2,\"dy\":-0.1}}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(postitService);
        }

        @Test
        @DisplayName("1.0 은 막는다 — 좌표가 좌상단 모서리라 포스트잇이 통째로 문 밖에 놓인다")
        void 정확히_1은_400() throws Exception {
            mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"positionRequest\":{\"dx\":1.0,\"dy\":0.2}}"))
                    .andExpect(status().isBadRequest());

            mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"positionRequest\":{\"dx\":0.2,\"dy\":1.0}}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(postitService);
        }

        @Test
        @DisplayName("경계값 0.0 과 0.95 는 통과한다 — 가장자리에 일부 걸치는 것은 허용")
        void 경계값_허용() throws Exception {
            given(postitService.patchPostIt(any(), any(), any())).willReturn(storedPostIt(0.0, 0.95));

            mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"positionRequest\":{\"dx\":0.0,\"dy\":0.95}}"))
                    .andExpect(status().isOk());
        }
    }

    @Test
    @DisplayName("빈 본문도 받는다 — 바꿀 것이 없다는 뜻이다")
    void 빈본문() throws Exception {
        given(postitService.patchPostIt(any(), any(), any())).willReturn(storedPostIt(0.1, 0.2));

        mockMvc.perform(patch("/api/postIt/{postItId}", postItId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());

        PostItCommand command = capturedCommand();
        assertThat(command.hasPosition()).isFalse();
        assertThat(command.hasFieldsOtherThanPosition()).isFalse();
    }

    private PostItCommand capturedCommand() {
        ArgumentCaptor<PostItCommand> captor = ArgumentCaptor.forClass(PostItCommand.class);
        verify(postitService).patchPostIt(any(), any(), captor.capture());
        return captor.getValue();
    }

    private PostIt storedPostIt(final double dx, final double dy) {
        Users author = Users.builder().id(UUID.randomUUID()).name("작성자").build();

        PostIt postIt = PostIt.builder()
                .id(postItId)
                .ownerDoor(Door.builder().id(UUID.randomUUID()).build())
                .authorUser(author)
                .message("원본 내용")
                .color(Color.PINK)
                .visibleToPublic(true)
                .position(Position.builder().dx(dx).dy(dy).build())
                .build();
        postIt.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        return postIt;
    }
}
