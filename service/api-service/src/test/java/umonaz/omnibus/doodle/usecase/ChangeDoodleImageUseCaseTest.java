package umonaz.omnibus.doodle.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.in.ReleaseAssetService;
import umonaz.omnibus.asset.service.AssetService;
import umonaz.omnibus.doodle.domain.command.DoodleImageCommand;
import umonaz.omnibus.doodle.exception.DoodleInvalidImageException;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.port.out.DoorLoader;
import umonaz.omnibus.file.UploadFile;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChangeDoodleImageUseCase — 문의 낙서 PNG 교체·삭제")
class ChangeDoodleImageUseCaseTest {

    private static final byte[] PNG_HEADER = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    @Mock
    private DoorLoader doorLoader;

    @Mock
    private AssetService assetService;

    @Mock
    private ReleaseAssetService releaseAssetService;

    @InjectMocks
    private ChangeDoodleImageUseCase changeDoodleImageUseCase;

    private final UUID doorId = UUID.randomUUID();

    private final UUID uploaderId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(changeDoodleImageUseCase, "assetFullUrl", "http://localhost:8808/api/asset/");
    }

    private static Asset assetOf(final UUID ownerId) {
        return Asset.builder()
                .id(UUID.randomUUID())
                .uploaderId(ownerId)
                .contentType("image/png")
                .fileName(UUID.randomUUID() + ".png")
                .build();
    }

    private Door doorWith(final Asset doodleImage) {
        final Door door = Door.builder().id(doorId).doodleImage(doodleImage).build();
        given(doorLoader.loadById(doorId)).willReturn(door);
        return door;
    }

    private static UploadFile pngOf(final byte[] header) {
        final byte[] bytes = new byte[Math.max(header.length, 64)];
        System.arraycopy(header, 0, bytes, 0, header.length);
        return new UploadFile() {
            @Override
            public byte[] getBytes() {
                return bytes;
            }

            @Override
            public String originalFilename() {
                return "doodle.png";
            }

            @Override
            public String contentType() {
                return "image/png";
            }

            @Override
            public long getSize() {
                return bytes.length;
            }

            @Override
            public InputStream getInputStream() {
                return new ByteArrayInputStream(bytes);
            }

            @Override
            public String uuidFileName() {
                return "uuid-doodle.png";
            }

            @Override
            public String encryptFileName() {
                return "encrypted";
            }
        };
    }

    private DoodleImageCommand commandWith(final UploadFile image) {
        return DoodleImageCommand.builder()
                .doorId(doorId)
                .uploaderId(uploaderId)
                .image(image)
                .build();
    }

    @Test
    @DisplayName("낙서가 없던 문에 저장하면 새 자산을 붙이고 회수할 것은 없다")
    void 첫_저장은_회수하지_않는다() {
        Door door = doorWith(null);
        Asset uploaded = assetOf(uploaderId);
        given(assetService.createAsset(any(AssetCommand.class))).willReturn(uploaded);

        Asset result = changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER)));

        assertThat(result).isEqualTo(uploaded);
        assertThat(door.getDoodleImage()).isEqualTo(uploaded);
        then(releaseAssetService).should(never()).execute(any(), any());
    }

    /**
     * 피드 낙서는 올린 사람과 이전 낙서를 올린 사람이 다르다. 「지금 요청한 사람」을 회수 주인으로 넘기면 {@code isUploadedBy} 가 false 라
     * 남이 올린 이전 낙서 파일이 영영 스토리지에 남는다.
     */
    @Test
    @DisplayName("교체하면 이전 자산을 그 자산의 업로더 앞으로 회수에 넘긴다")
    void 교체하면_이전_자산을_회수에_넘긴다() {
        UUID previousUploaderId = UUID.randomUUID();
        Asset previous = assetOf(previousUploaderId);
        Door door = doorWith(previous);
        Asset uploaded = assetOf(uploaderId);
        given(assetService.createAsset(any(AssetCommand.class))).willReturn(uploaded);

        changeDoodleImageUseCase.execute(commandWith(pngOf(PNG_HEADER)));

        assertThat(door.getDoodleImage()).isEqualTo(uploaded);
        then(releaseAssetService).should().execute(previous, previousUploaderId);
    }

    /** 거절할 요청이 스토리지에 파일을 하나 남긴 뒤여서는 안 된다. */
    @Test
    @DisplayName("PNG 가 아니면 문을 읽지도, 자산을 만들지도 않고 거절한다")
    void png_가_아니면_저장_전에_거절한다() {
        assertThatThrownBy(() -> changeDoodleImageUseCase.execute(
                        commandWith(pngOf(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}))))
                .isInstanceOf(DoodleInvalidImageException.class);

        then(doorLoader).should(never()).loadById(any());
        then(assetService).should(never()).createAsset(any());
    }

    @Test
    @DisplayName("삭제하면 낙서를 비우고 붙어 있던 자산을 회수에 넘긴다")
    void 삭제하면_자산을_회수에_넘긴다() {
        Asset previous = assetOf(uploaderId);
        Door door = doorWith(previous);

        changeDoodleImageUseCase.execute(doorId);

        assertThat(door.getDoodleImage()).isNull();
        then(releaseAssetService).should().execute(previous, uploaderId);
    }

    /** 두 번 눌러도 결과가 같아야 앱이 삭제 버튼을 언제 열어 둘지 따로 계산하지 않는다. */
    @Test
    @DisplayName("낙서가 없는 문을 삭제해도 오류 없이 넘어간다")
    void 낙서가_없어도_삭제는_성공한다() {
        Door door = doorWith(null);

        changeDoodleImageUseCase.execute(doorId);

        assertThat(door.getDoodleImage()).isNull();
        then(releaseAssetService).should(never()).execute(any(), any());
    }
}
