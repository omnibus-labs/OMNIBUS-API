package umonaz.omnibus.api.asset.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.asset.service.AssetService;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.exception.StorageQuotaExceededException;

@DisplayName("AssetController")
class AssetControllerTest {

    private static final String IMAGE_PREFIX = "http://localhost/api/asset/";

    private MockMvc mockMvc;
    private AssetService assetService;
    private UUID loginUserId;

    @BeforeEach
    void setUp() {
        assetService = mock(AssetService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AssetController(assetService, IMAGE_PREFIX))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();

        loginUserId = UUID.randomUUID();
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(NiceAuthenticationToken.of(List.of(), loginUserId, "token"));
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private MockMultipartFile imageOf(final byte[] content) {
        return new MockMultipartFile("file", "sample.png", "image/png", content);
    }

    @Nested
    @DisplayName("POST /api/asset/upload — 업로드")
    class UploadFile {

        @Test
        @DisplayName("업로더로 로그인한 사용자를 넘긴다")
        void upload_passesLoginUserAsOwner() throws Exception {
            given(assetService.createAsset(ArgumentMatchers.any(AssetCommand.class)))
                    .willReturn(Asset.builder()
                            .id(UUID.randomUUID())
                            .contentType("image/png")
                            .assetType(AssetType.SERVICE)
                            .fullURI(IMAGE_PREFIX.concat("encrypted"))
                            .build());

            mockMvc.perform(multipart("/api/asset/upload").file(imageOf(new byte[] {1, 2, 3})))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.contentType").value("image/png"));

            ArgumentCaptor<AssetCommand> command = ArgumentCaptor.forClass(AssetCommand.class);
            Mockito.verify(assetService).createAsset(command.capture());
            assertThat(command.getValue().ownerId()).isEqualTo(loginUserId);
            assertThat(command.getValue().file().getSize()).isEqualTo(3L);
        }

        @Test
        @DisplayName("한도를 넘기면 413 과 함께 남은 용량을 내려준다")
        void upload_quotaExceeded_returns413WithStorageDetail() throws Exception {
            willThrow(new StorageQuotaExceededException(520_000_000L, 524_288_000L, 8_388_608L))
                    .given(assetService)
                    .createAsset(ArgumentMatchers.any(AssetCommand.class));

            mockMvc.perform(multipart("/api/asset/upload").file(imageOf(new byte[] {1})))
                    .andExpect(status().isPayloadTooLarge())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("USER-STORAGE-001"))
                    .andExpect(jsonPath("$.error.message").value("저장 용량이 부족합니다."))
                    .andExpect(jsonPath("$.error.data.usedStorage").value(520000000))
                    .andExpect(jsonPath("$.error.data.totalStorage").value(524288000))
                    .andExpect(jsonPath("$.error.data.requiredBytes").value(8388608))
                    .andExpect(jsonPath("$.error.data.availableBytes").value(4288000));
        }

        @Test
        @DisplayName("미인증 상태면 업로드를 시도하지 않는다")
        void upload_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(multipart("/api/asset/upload").file(imageOf(new byte[] {1})))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));

            verifyNoInteractions(assetService);
        }
    }
}
