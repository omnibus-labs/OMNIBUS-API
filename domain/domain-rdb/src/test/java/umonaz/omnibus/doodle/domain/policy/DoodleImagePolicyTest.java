package umonaz.omnibus.doodle.domain.policy;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.doodle.exception.DoodleInvalidImageException;
import umonaz.omnibus.file.UploadFile;

@DisplayName("DoodleImagePolicy — 낙서로 받아 줄 파일 판정")
class DoodleImagePolicyTest {

    private static final byte[] PNG_HEADER = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    private static final byte[] JPEG_HEADER = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};

    private static UploadFile file(final byte[] header, final String contentType, final int size) {
        final byte[] bytes = new byte[Math.max(size, header.length)];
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
                return contentType;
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

    private static UploadFile png(final int width, final int height) {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB), "png", out);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        final byte[] bytes = out.toByteArray();
        return file(bytes, "image/png", bytes.length);
    }

    @Test
    @DisplayName("PNG 시그니처로 시작하고 상한 안이면 통과한다")
    void png_는_통과한다() {
        assertThatCode(() -> DoodleImagePolicy.validate(file(PNG_HEADER, "image/png", 30 * 1024)))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Content-Type 이 image/png 여도 내용이 PNG 가 아니면 거절한다")
    void 내용이_png_가_아니면_거절한다() {
        assertThatThrownBy(() -> DoodleImagePolicy.validate(file(JPEG_HEADER, "image/png", 30 * 1024)))
                .isInstanceOf(DoodleInvalidImageException.class);
    }

    @Test
    @DisplayName("상한(512KB)을 넘으면 거절한다")
    void 상한을_넘으면_거절한다() {
        assertThatThrownBy(() -> DoodleImagePolicy.validate(
                        file(PNG_HEADER, "image/png", (int) DoodleImagePolicy.MAX_BYTES + 1)))
                .isInstanceOf(DoodleInvalidImageException.class);
    }

    @Test
    @DisplayName("상한과 같은 크기는 통과한다")
    void 상한과_같으면_통과한다() {
        assertThatCode(() ->
                        DoodleImagePolicy.validate(file(PNG_HEADER, "image/png", (int) DoodleImagePolicy.MAX_BYTES)))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("빈 파일은 거절한다")
    void 빈_파일은_거절한다() {
        assertThatThrownBy(() -> DoodleImagePolicy.validate(file(new byte[0], "image/png", 0)))
                .isInstanceOf(DoodleInvalidImageException.class);
    }

    @Test
    @DisplayName("권장 비율(3:5, 500×833) PNG 를 통과시킨다")
    void 권장_비율_png_는_통과한다() {
        assertThatCode(() -> DoodleImagePolicy.validate(png(500, 833))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("예전 권장이던 정사각형(500×500) PNG 도 그대로 통과시킨다")
    void 정사각형_png_도_통과한다() {
        assertThatCode(() -> DoodleImagePolicy.validate(png(500, 500))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("PNG 시그니처보다 짧은 파일은 거절한다")
    void 시그니처보다_짧으면_거절한다() {
        assertThatThrownBy(() -> DoodleImagePolicy.validate(file(new byte[] {(byte) 0x89, 'P'}, "image/png", 2)))
                .isInstanceOf(DoodleInvalidImageException.class);
    }
}
