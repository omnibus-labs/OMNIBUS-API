package umonaz.omnibus.asset.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.in.GetAssetService;
import umonaz.omnibus.asset.port.in.GetImageService;
import umonaz.omnibus.asset.port.in.RegisterAssetService;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.file.UploadFile;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.StorageQuotaExceededException;
import umonaz.omnibus.users.port.in.GetUserService;

@ExtendWith(MockitoExtension.class)
@DisplayName("AssetFacade")
class AssetFacadeTest {

    @Mock
    private GetAssetService getAssetService;

    @Mock
    private RegisterAssetService registerAssetService;

    @Mock
    private GetImageService getImageService;

    @Mock
    private GetUserService getUserService;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private AssetFacade assetFacade;

    private final UUID uploaderId = UUID.randomUUID();

    private AssetCommand commandOf(final long fileSize) {
        return AssetCommand.builder()
                .file(new StubUploadFile(fileSize))
                .prefixPath("http://localhost/api/asset/")
                .uploaderId(uploaderId)
                .build();
    }

    private void givenUploader(final Long totalStorage) {
        given(getUserService.execute(uploaderId))
                .willReturn(Users.builder()
                        .id(uploaderId)
                        .totalStroage(totalStorage)
                        .build());
    }

    @Nested
    @DisplayName("createAsset — 업로드")
    class CreateAsset {

        @Test
        @DisplayName("한도 이내면 업로더와 파일 크기를 기록해 저장한다")
        void createAsset_withinQuota_persistsOwnerAndSize() {
            givenUploader(1_000L);
            given(getAssetService.sumUsedStorage(uploaderId)).willReturn(400L);
            given(registerAssetService.execute(any(Asset.class))).willAnswer(invocation -> invocation.getArgument(0));

            assetFacade.createAsset(commandOf(300L));

            ArgumentCaptor<Asset> saved = ArgumentCaptor.forClass(Asset.class);
            then(registerAssetService).should().execute(saved.capture());
            assertThat(saved.getValue().getUploaderId()).isEqualTo(uploaderId);
            assertThat(saved.getValue().getFileSize()).isEqualTo(300L);
        }

        @Test
        @DisplayName("합계가 한도를 넘기면 저장도 업로드 이벤트도 없이 거절한다")
        void createAsset_exceedsQuota_rejectsBeforePersisting() {
            givenUploader(1_000L);
            given(getAssetService.sumUsedStorage(uploaderId)).willReturn(900L);

            assertThatThrownBy(() -> assetFacade.createAsset(commandOf(200L)))
                    .isInstanceOf(StorageQuotaExceededException.class)
                    .satisfies(thrown -> {
                        StorageQuotaExceededException ex = (StorageQuotaExceededException) thrown;
                        assertThat(ex.getUsedStorage()).isEqualTo(900L);
                        assertThat(ex.getTotalStorage()).isEqualTo(1_000L);
                        assertThat(ex.getRequiredBytes()).isEqualTo(200L);
                        assertThat(ex.getAvailableBytes()).isEqualTo(100L);
                    });

            then(registerAssetService).should(never()).execute(any());
            then(eventPublisher).should(never()).publish(any());
        }

        @Test
        @DisplayName("남은 용량과 파일 크기가 정확히 같으면 통과한다")
        void createAsset_exactlyFillsQuota_passes() {
            givenUploader(1_000L);
            given(getAssetService.sumUsedStorage(uploaderId)).willReturn(700L);
            given(registerAssetService.execute(any(Asset.class))).willAnswer(invocation -> invocation.getArgument(0));

            assetFacade.createAsset(commandOf(300L));

            then(registerAssetService).should().execute(any(Asset.class));
        }

        @Test
        @DisplayName("한도가 비어 있는 사용자는 기본 500MB 를 적용한다")
        void createAsset_nullTotalStorage_usesDefault() {
            givenUploader(null);
            given(getAssetService.sumUsedStorage(uploaderId)).willReturn(Users.DEFAULT_TOTAL_STORAGE);

            assertThatThrownBy(() -> assetFacade.createAsset(commandOf(1L)))
                    .isInstanceOf(StorageQuotaExceededException.class)
                    .satisfies(thrown -> assertThat(((StorageQuotaExceededException) thrown).getTotalStorage())
                            .isEqualTo(Users.DEFAULT_TOTAL_STORAGE));
        }
    }

    /** 크기 외에는 검증 대상이 아니라 최소 구현만 둔다. */
    private record StubUploadFile(long size) implements UploadFile {

        @Override
        public byte[] getBytes() {
            return new byte[0];
        }

        @Override
        public String originalFilename() {
            return "sample.png";
        }

        @Override
        public String contentType() {
            return "image/png";
        }

        @Override
        public long getSize() {
            return size;
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(getBytes());
        }

        @Override
        public String uuidFileName() {
            return "uuid-sample.png";
        }

        @Override
        public String encryptFileName() {
            return "encrypted-sample";
        }
    }
}
