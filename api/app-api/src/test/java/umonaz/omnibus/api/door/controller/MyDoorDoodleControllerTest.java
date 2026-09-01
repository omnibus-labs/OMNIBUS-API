package umonaz.omnibus.api.door.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import umonaz.omnibus.ad.facade.DoorAdFacade;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.doodle.exception.DoodleInvalidImageException;
import umonaz.omnibus.doodle.service.DoodleService;
import umonaz.omnibus.door.facade.DoorFacade;
import umonaz.omnibus.file.UploadFile;
import umonaz.omnibus.support.LoginTokenResolver;

@DisplayName("MyDoorController — 내 문 낙서 저장·삭제 (/api/mydoor/doodles)")
class MyDoorDoodleControllerTest {

    private static final byte[] PNG_BYTES = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x01, 0x02};

    private static final String DOODLE_URL = "http://localhost:8808/api/asset/9f2c1b";

    private MockMvc mockMvc;
    private DoodleService doodleService;

    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        doodleService = mock(DoodleService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new MyDoorController(mock(DoorFacade.class), mock(DoorAdFacade.class), doodleService))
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

    private static Asset assetWithUrl() {
        return Asset.builder()
                .id(UUID.randomUUID())
                .contentType("image/png")
                .fullURI(DOODLE_URL)
                .build();
    }

    private ResultActions saveMyDoodle() throws Exception {
        return mockMvc.perform(multipart("/api/mydoor/doodles")
                .file(new MockMultipartFile("doodleImage", "doodle.png", "image/png", PNG_BYTES)));
    }

    @Test
    @DisplayName("지우개로 고친 낙서를 저장하면 교체된 URL 을 내려준다")
    void 저장_성공시_URL_을_내려준다() throws Exception {
        given(doodleService.saveMyDoodleImage(anyString(), any(UploadFile.class)))
                .willReturn(assetWithUrl());

        saveMyDoodle()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.doodleImageUrl").value(DOODLE_URL));
    }

    /** 문 id 를 받지 않으므로 대상은 로그인 토큰의 사용자로만 정해진다. 남의 문을 지목할 경로가 없다는 것을 계약으로 못 박는다. */
    @Test
    @DisplayName("저장 대상은 요청이 아니라 로그인 사용자의 문으로 정해진다")
    void 저장_대상은_로그인_사용자의_문이다() throws Exception {
        given(doodleService.saveMyDoodleImage(anyString(), any(UploadFile.class)))
                .willReturn(assetWithUrl());

        saveMyDoodle().andExpect(status().isOk());

        verify(doodleService).saveMyDoodleImage(eq(loginUserId.toString()), any(UploadFile.class));
    }

    @Test
    @DisplayName("PNG 가 아니면 DOODLE-003 으로 거절한다")
    void png_가_아니면_거절한다() throws Exception {
        willThrow(new DoodleInvalidImageException())
                .given(doodleService)
                .saveMyDoodleImage(anyString(), any(UploadFile.class));

        saveMyDoodle()
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.errorCode").value("DOODLE-003"));
    }

    /** 삭제 응답이 저장과 같은 모양이라야 앱이 두 결과를 같은 방식으로 화면에 반영한다. */
    @Test
    @DisplayName("삭제하면 doodleImageUrl 이 null 인 응답을 내려준다")
    void 삭제하면_null_을_내려준다() throws Exception {
        mockMvc.perform(delete("/api/mydoor/doodles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.doodleImageUrl").doesNotExist());

        verify(doodleService).deleteMyDoodleImage(loginUserId.toString());
    }
}
