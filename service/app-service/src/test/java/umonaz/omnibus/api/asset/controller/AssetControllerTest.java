package umonaz.omnibus.api.asset.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import javax.imageio.ImageIO;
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

    /**
     * 진짜 PNG 바이트로 만든 업로드 파일.
     *
     * <p>앞서는 아무 바이트에 {@code image/png} 헤더만 붙여 썼다. 이제 MIME 은 헤더가 아니라 파일 내용으로 판정하므로, 그 픽스처로는
     * {@code text/plain} 이 나온다. 검증이 실제 동작을 흉내 내려면 진짜 PNG 여야 한다.
     */
    private static MockMultipartFile imageFile() {
        return new MockMultipartFile("file", "profile.png", "image/png", pngBytes());
    }

    private static byte[] pngBytes() {
        try {
            final ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB), "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("테스트용 PNG 를 만들지 못했습니다", e);
        }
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
            assertThat(asset.getContentType()).isEqualTo("image/png");
            assertThat(asset.getFileSize()).isEqualTo(pngBytes().length);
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

    @Nested
    @DisplayName("GET /api/asset — 내 자산 목록")
    class FindImages {

        @Test
        @DisplayName("로그인 사용자가 올린 자산만 조회한다")
        void listsOnlyLoginUsersAssets() throws Exception {
            Asset mine = Asset.builder()
                    .id(UUID.randomUUID())
                    .contentType("image/png")
                    .fullURI(IMAGE_PREFIX + "mine")
                    .uploaderId(loginUserId)
                    .build();
            given(assetService.findAssets(loginUserId)).willReturn(List.of(mine));

            mockMvc.perform(get("/api/asset"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.length()").value(1))
                    .andExpect(jsonPath("$.data[0].id").value(mine.getId().toString()));

            verify(assetService).findAssets(loginUserId);
        }

        @Test
        @DisplayName("미인증 상태에서는 목록을 조회하지 않는다")
        void unauthenticatedDoesNotList() throws Exception {
            SecurityContextHolder.clearContext();

            mockMvc.perform(get("/api/asset"))
                    .andExpect(jsonPath("$.error.errorCode").value("AUTH-001"));

            verifyNoInteractions(assetService);
        }
    }

    @Nested
    @DisplayName("GET /api/asset/{path} — 자산 조회")
    class LoadImage {

        private Asset storedAsset(final String contentType) {
            return Asset.builder()
                    .id(UUID.randomUUID())
                    .contentType(contentType)
                    .fileName("stored-name")
                    .encryptFileName("encrypted-name")
                    .uploaderId(loginUserId)
                    .build();
        }

        @Test
        @DisplayName("이미지는 판정된 Content-Type 으로 내려간다")
        void load_image_streamsWithStoredContentType() throws Exception {
            given(assetService.findAsset("encrypted-name")).willReturn(storedAsset("image/png"));
            given(assetService.findImage(any(Asset.class))).willReturn(outputStream -> {});

            mockMvc.perform(get("/api/asset/{path}", "encrypted-name"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Type", "image/png"));
        }

        /**
         * 업로드 관문이 닫히기 전에 저장된 행을 막는 자리다.
         *
         * <p>여기가 열리면 {@code text/html} 로 저장된 자산이 서비스 도메인에서 문서로 렌더링된다. 세션 쿠키가 같은 도메인에 있으므로
         * 그대로 계정 탈취로 이어진다.
         */
        @Test
        @DisplayName("이미지가 아닌 자산은 스트리밍하지 않는다")
        void load_nonImage_rejected() throws Exception {
            given(assetService.findAsset("encrypted-name")).willReturn(storedAsset("text/html"));

            mockMvc.perform(get("/api/asset/{path}", "encrypted-name"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.errorCode").value("ASSET-004"));

            verify(assetService, never()).findImage(any(Asset.class));
        }

        @Test
        @DisplayName("content_type 이 비어 있는 옛 자산도 스트리밍하지 않는다")
        void load_nullContentType_rejected() throws Exception {
            given(assetService.findAsset("encrypted-name")).willReturn(storedAsset(null));

            mockMvc.perform(get("/api/asset/{path}", "encrypted-name"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.errorCode").value("ASSET-004"));

            verify(assetService, never()).findImage(any(Asset.class));
        }

        @Test
        @DisplayName("응답이 문서로 해석되더라도 스크립트가 돌지 않도록 CSP 를 단다")
        void load_image_carriesContentSecurityPolicy() throws Exception {
            given(assetService.findAsset("encrypted-name")).willReturn(storedAsset("image/png"));
            given(assetService.findImage(any(Asset.class))).willReturn(outputStream -> {});

            mockMvc.perform(get("/api/asset/{path}", "encrypted-name"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Security-Policy", "default-src 'none'; sandbox"))
                    .andExpect(header().string("Content-Disposition", "inline"));
        }
    }
}
