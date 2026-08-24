package umonaz.omnibus.api.asset.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import umonaz.omnibus.advice.GlobalExceptionAdvice;
import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.service.AssetService;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.file.MultipartImageFile;
import umonaz.omnibus.support.LoginTokenResolver;
import umonaz.omnibus.users.exception.StorageQuotaExceededException;

@DisplayName("AssetController")
class AssetControllerTest {

    private static final String IMAGE_PREFIX = "https://cdn.example.com/api/asset/";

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
        NiceAuthenticationToken auth = NiceAuthenticationToken.of(List.of(), loginUserId, "token");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private static MockMultipartFile imageFile() {
        return new MockMultipartFile("file", "profile.png", "image/png", "fake-image-bytes".getBytes());
    }

    private static Asset uploadedAsset(final UUID uploaderId) {
        return Asset.builder()
                .id(UUID.randomUUID())
                .contentType("image/png")
                .fullURI(IMAGE_PREFIX.concat("encrypted-name"))
                .uploaderId(uploaderId)
                .build();
    }

    @Nested
    @DisplayName("POST /api/asset/upload — 파일 업로드")
    class UploadFile {

        @Test
        @DisplayName("업로드하면 로그인 사용자가 업로더로 기록된다")
        void upload_recordsLoginUserAsUploader() throws Exception {
            given(assetService.createAsset(any(AssetCommand.class))).willReturn(uploadedAsset(loginUserId));

            mockMvc.perform(multipart("/api/asset/upload").file(imageFile()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.contentType").value("image/png"));

            ArgumentCaptor<AssetCommand> captor = ArgumentCaptor.forClass(AssetCommand.class);
            verify(assetService).createAsset(captor.capture());
            assertThat(captor.getValue().uploaderId()).isEqualTo(loginUserId);
        }

        @Test
        @DisplayName("업로더가 그대로 Asset 엔티티에 실린다")
        void assetCommand_carriesUploaderToEntity() {
            AssetCommand command = AssetCommand.builder()
                    .file(MultipartImageFile.of(imageFile()))
                    .prefixPath(IMAGE_PREFIX)
                    .uploaderId(loginUserId)
                    .build();

            Asset asset = command.toEntity();

            assertThat(asset.getUploaderId()).isEqualTo(loginUserId);
            assertThat(asset.isUploadedBy(loginUserId)).isTrue();
            assertThat(asset.isUploadedBy(UUID.randomUUID())).isFalse();
            assertThat(asset.isImage()).isTrue();
            assertThat(asset.getFileSize()).isEqualTo("fake-image-bytes".length());
        }

        @Test
        @DisplayName("저장 용량 한도를 넘기면 413 과 함께 남은 용량을 내려준다")
        void upload_quotaExceeded_returns413WithStorageDetail() throws Exception {
            willThrow(new StorageQuotaExceededException(520_000_000L, 524_288_000L, 8_388_608L))
                    .given(assetService)
                    .createAsset(any(AssetCommand.class));

            mockMvc.perform(multipart("/api/asset/upload").file(imageFile()))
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
        @DisplayName("소유자가 없는 공용 에셋은 누구의 것도 아니다")
        void publicAsset_isOwnedByNobody() {
            Asset publicAsset = uploadedAsset(null);

            assertThat(publicAsset.isUploadedBy(loginUserId)).isFalse();
            assertThat(publicAsset.isUploadedBy(null)).isFalse();
        }

        @Test
        @DisplayName("이미지가 아닌 contentType 은 isImage 가 false")
        void nonImageContentType_isNotImage() {
            Asset pdf = Asset.builder()
                    .id(UUID.randomUUID())
                    .contentType("application/pdf")
                    .uploaderId(loginUserId)
                    .build();

            assertThat(pdf.isImage()).isFalse();
            assertThat(Asset.builder().id(UUID.randomUUID()).build().isImage()).isFalse();
        }

        @Test
        @DisplayName("미인증 상태에서 업로드 시 400 반환")
        void upload_unauthenticated_returns400() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(multipart("/api/asset/upload").file(imageFile()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));

            verifyNoInteractions(assetService);
        }
    }
}
