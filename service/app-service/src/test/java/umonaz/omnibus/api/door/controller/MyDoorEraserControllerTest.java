package umonaz.omnibus.api.door.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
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
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.ad.facade.DoorAdFacade;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.doodle.service.DoodleService;
import umonaz.omnibus.door.domain.model.constant.EraserSource;
import umonaz.omnibus.door.exception.InsufficientFreeEraserException;
import umonaz.omnibus.door.facade.DoorFacade;
import umonaz.omnibus.support.LoginTokenResolver;

@DisplayName("MyDoorController — 무료 지우개 1회 차감 (POST /api/mydoor/eraser/use)")
class MyDoorEraserControllerTest {

    private MockMvc mockMvc;
    private DoorFacade doorFacade;

    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        doorFacade = mock(DoorFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new MyDoorController(doorFacade, mock(DoorAdFacade.class), mock(DoodleService.class)))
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

    private ResultActions useEraser(final String body) throws Exception {
        return mockMvc.perform(post("/api/mydoor/eraser/use")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    @DisplayName("차감에 성공하면 남은 잔량을 내려준다")
    void 차감_성공시_잔량을_내려준다() throws Exception {
        given(doorFacade.useEraser(loginUserId.toString(), EraserSource.FREE)).willReturn(2);

        useEraser("{\"source\":\"free\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.eraserCount").value(2));
    }

    /**
     * 문 id 를 받지 않으므로 대상은 로그인 토큰의 사용자로만 정해진다. 남의 문을 지목할 경로가 없다는 것을 계약으로 못 박는다.
     */
    @Test
    @DisplayName("차감 대상은 요청 본문이 아니라 로그인 사용자로 정해진다")
    void 대상은_로그인_사용자다() throws Exception {
        given(doorFacade.useEraser(anyString(), any())).willReturn(2);

        useEraser("{\"source\":\"free\"}").andExpect(status().isOk());

        verify(doorFacade).useEraser(loginUserId.toString(), EraserSource.FREE);
    }

    @Test
    @DisplayName("잔량이 없으면 DOOR-004 로 거절해 지우개 모드에 들어가지 못하게 한다")
    void 잔량이_없으면_거절한다() throws Exception {
        willThrow(new InsufficientFreeEraserException())
                .given(doorFacade)
                .useEraser(loginUserId.toString(), EraserSource.FREE);

        useEraser("{\"source\":\"free\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.errorCode").value("DOOR-004"));
    }

    /**
     * Jackson 기본 enum 변환은 알 수 없는 값을 HttpMessageNotReadableException 으로 감싸 오류 코드를 잃는다. 앱이 잔량 부족과
     * 잘못된 요청을 구분해야 하므로 코드가 살아 내려오는지 확인한다.
     */
    @Test
    @DisplayName("지원하지 않는 source 는 DOOR-005 로 거절한다")
    void 잘못된_source_는_거절한다() throws Exception {
        useEraser("{\"source\":\"paid\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.errorCode").value("DOOR-005"));

        verify(doorFacade, never()).useEraser(anyString(), any());
    }

    @Test
    @DisplayName("rewarded 도 재원으로 받는다 — 무료를 다 쓴 뒤 광고로 지우는 경로다")
    void rewarded_를_재원으로_받는다() throws Exception {
        given(doorFacade.useEraser(loginUserId.toString(), EraserSource.REWARDED))
                .willReturn(0);

        useEraser("{\"source\":\"rewarded\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.eraserCount").value(0));

        verify(doorFacade).useEraser(loginUserId.toString(), EraserSource.REWARDED);
    }

    @Test
    @DisplayName("source 가 없으면 차감하지 않고 400 으로 돌려보낸다")
    void source_가_없으면_거절한다() throws Exception {
        useEraser("{}").andExpect(status().isBadRequest());

        verify(doorFacade, never()).useEraser(anyString(), any());
    }
}
