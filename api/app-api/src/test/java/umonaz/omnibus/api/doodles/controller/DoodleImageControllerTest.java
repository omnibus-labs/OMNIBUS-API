package umonaz.omnibus.api.doodles.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.doodle.exception.DoodleInvalidImageException;
import umonaz.omnibus.doodle.service.DoodleService;
import umonaz.omnibus.door.exception.DoorNotFoundException;
import umonaz.omnibus.file.UploadFile;
import umonaz.omnibus.support.LoginTokenResolver;

@DisplayName("DoodlesController — 피드 낙서 PNG 저장 (POST /api/doodles/{doorId})")
class DoodleImageControllerTest {

    private static final byte[] PNG_BYTES = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x01, 0x02};

    private static final String DOODLE_URL = "http://localhost:8808/api/asset/9f2c1b";

    private MockMvc mockMvc;
    private DoodleService doodleService;

    private UUID loginUserId;
    private UUID doorId;

    @BeforeEach
    void setUp() {
        doodleService = mock(DoodleService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new DoodlesController(doodleService))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        doorId = UUID.randomUUID();

        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private static Asset assetWithUrl() {
        return Asset.builder()
                .id(UUID.randomUUID())
                .contentType("image/png")
                .fullURI(DOODLE_URL)
                .build();
    }

    private ResultActions saveDoodle(final UUID targetDoorId) throws Exception {
        return mockMvc.perform(multipart("/api/doodles/{doorId}", targetDoorId)
                .file(new MockMultipartFile("doodleImage", "doodle.png", "image/png", PNG_BYTES)));
    }

    @Test
    @DisplayName("저장에 성공하면 교체된 낙서 URL 을 내려준다")
    void 저장_성공시_URL_을_내려준다() throws Exception {
        given(doodleService.saveDoodleImage(any(UUID.class), any(UUID.class), any(UploadFile.class)))
                .willReturn(assetWithUrl());

        saveDoodle(doorId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.doodleImageUrl").value(DOODLE_URL));
    }

    /** 낙서가 붙는 대상은 경로의 문이고, 올린 사람은 로그인 토큰의 사용자다. 둘이 뒤바뀌면 남의 문 낙서가 자기 문에 저장된다. */
    @Test
    @DisplayName("경로의 문에 로그인 사용자 이름으로 저장한다")
    void 대상은_경로의_문_업로더는_로그인_사용자다() throws Exception {
        given(doodleService.saveDoodleImage(any(UUID.class), any(UUID.class), any(UploadFile.class)))
                .willReturn(assetWithUrl());

        saveDoodle(doorId).andExpect(status().isOk());

        verify(doodleService).saveDoodleImage(eq(doorId), eq(loginUserId), any(UploadFile.class));
    }

    @Test
    @DisplayName("PNG 가 아니면 DOODLE-003 으로 거절한다")
    void png_가_아니면_거절한다() throws Exception {
        willThrow(new DoodleInvalidImageException())
                .given(doodleService)
                .saveDoodleImage(any(UUID.class), any(UUID.class), any(UploadFile.class));

        saveDoodle(doorId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.errorCode").value("DOODLE-003"));
    }

    @Test
    @DisplayName("없는 문이면 DOOR-001 로 거절한다")
    void 없는_문이면_거절한다() throws Exception {
        willThrow(new DoorNotFoundException())
                .given(doodleService)
                .saveDoodleImage(any(UUID.class), any(UUID.class), any(UploadFile.class));

        saveDoodle(doorId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.errorCode").value("DOOR-001"));
    }
}
