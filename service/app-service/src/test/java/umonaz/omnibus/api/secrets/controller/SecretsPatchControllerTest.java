package umonaz.omnibus.api.secrets.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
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
import umonaz.omnibus.secrets.facade.SecretsFacade;
import umonaz.omnibus.secrets.rdb.command.SecretsCommand;
import umonaz.omnibus.secrets.rdb.core.constant.SecretsType;
import umonaz.omnibus.secrets.rdb.core.vo.Position;
import umonaz.omnibus.secrets.rdb.entity.Secrets;
import umonaz.omnibus.support.LoginTokenResolver;

/**
 * 비밀 orb 위치 수정(PATCH)이 좌표를 실제로 실어 보내는지 확인한다.
 *
 * <p>앱은 200 과 성공 토스트를 받고도 재실행하면 예전 좌표를 다시 봤다. 요청이 명령까지 좌표를 들고
 * 가는지, 응답에 갱신된 좌표가 담기는지를 여기서 못 박는다. 좌표가 저장까지 반영되는지는
 * {@code SecretsPositionPatchTest} 가 본다.
 */
@DisplayName("SecretsController — 비밀 수정(PATCH)")
class SecretsPatchControllerTest {

    private MockMvc mockMvc;
    private SecretsFacade secretsFacade;

    private UUID loginUserId;
    private UUID secretId;

    @BeforeEach
    void setUp() {
        secretsFacade = mock(SecretsFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new SecretsController(secretsFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        secretId = UUID.randomUUID();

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
    @DisplayName("위치만 수정")
    class PositionOnly {

        @Test
        @DisplayName("position 만 보내도 통과한다 — 필수 검증은 생성(Create)에만 걸려 있다")
        void 위치만_보내도_200() throws Exception {
            given(secretsFacade.patchSecrets(eq(secretId.toString()), any(), eq(loginUserId)))
                    .willReturn(storedSecret(0.42, 0.18));

            mockMvc.perform(patch("/api/secrets/{id}", secretId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"position\":{\"dx\":0.42,\"dy\":0.18}}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.position.dx").value(0.42))
                    .andExpect(jsonPath("$.data.position.dy").value(0.18));
        }

        @Test
        @DisplayName("좌표가 명령까지 실려 간다 — 다른 필드는 비어 있다")
        void 명령에_좌표가_담긴다() throws Exception {
            given(secretsFacade.patchSecrets(any(), any(), any())).willReturn(storedSecret(0.42, 0.18));

            mockMvc.perform(patch("/api/secrets/{id}", secretId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"position\":{\"dx\":0.42,\"dy\":0.18}}"))
                    .andExpect(status().isOk());

            SecretsCommand command = capturedCommand();
            assertThat(command.positionParam().dx()).isEqualTo(0.42);
            assertThat(command.positionParam().dy()).isEqualTo(0.18);
            assertThat(command.text()).isNull();
            assertThat(command.type()).isNull();
            assertThat(command.assetIds()).isNull();
        }

        @Test
        @DisplayName("position 을 빼면 위치 없는 명령이 된다 — 이 필드는 건드리지 않는다는 뜻이다")
        void 위치없는_요청() throws Exception {
            given(secretsFacade.patchSecrets(any(), any(), any())).willReturn(storedSecret(0.1, 0.2));

            mockMvc.perform(patch("/api/secrets/{id}", secretId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"text\":\"고친 내용\"}"))
                    .andExpect(status().isOk());

            SecretsCommand command = capturedCommand();
            assertThat(command.positionParam()).isNull();
            assertThat(command.text()).isEqualTo("고친 내용");
        }
    }

    @Nested
    @DisplayName("좌표 범위 검증")
    class PositionBounds {

        @Test
        @DisplayName("dx 가 상한을 넘으면 400 — 방 밖으로 나간 orb 는 다시 잡을 수 없다")
        void dx_범위초과_400() throws Exception {
            mockMvc.perform(patch("/api/secrets/{id}", secretId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"position\":{\"dx\":1.5,\"dy\":0.2}}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(secretsFacade);
        }

        @Test
        @DisplayName("음수 dy 도 400")
        void dy_음수_400() throws Exception {
            mockMvc.perform(patch("/api/secrets/{id}", secretId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"position\":{\"dx\":0.2,\"dy\":-0.1}}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(secretsFacade);
        }

        @Test
        @DisplayName("1.0 은 막는다 — 좌표가 좌상단 모서리라 orb 가 통째로 방 밖에 놓인다")
        void 정확히_1은_400() throws Exception {
            mockMvc.perform(patch("/api/secrets/{id}", secretId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"position\":{\"dx\":1.0,\"dy\":0.2}}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(secretsFacade);
        }

        @Test
        @DisplayName("경계값 0.0 과 상한(0.95)은 허용한다")
        void 경계값_허용() throws Exception {
            given(secretsFacade.patchSecrets(any(), any(), any())).willReturn(storedSecret(0.0, 0.95));

            mockMvc.perform(patch("/api/secrets/{id}", secretId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"position\":{\"dx\":0.0,\"dy\":0.95}}"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("한쪽 축만 담아 보내면 400 — 나머지 축이 null 로 저장되어 좌표가 깨진다")
        void 반쪽_좌표_400() throws Exception {
            mockMvc.perform(patch("/api/secrets/{id}", secretId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"position\":{\"dx\":0.42}}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(secretsFacade);
        }
    }

    private SecretsCommand capturedCommand() {
        ArgumentCaptor<SecretsCommand> captor = ArgumentCaptor.forClass(SecretsCommand.class);
        verify(secretsFacade).patchSecrets(any(), captor.capture(), any());
        return captor.getValue();
    }

    private Secrets storedSecret(final double dx, final double dy) {
        Secrets secret = Secrets.builder()
                .text("여기 비밀이 하나 있어요")
                .type(SecretsType.TEXT)
                .position(Position.builder().dx(dx).dy(dy).build())
                .build();
        secret.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        secret.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return secret;
    }
}
