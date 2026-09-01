package umonaz.omnibus.doodle.domain.policy;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.doodle.exception.DoodleInvalidImageException;
import umonaz.omnibus.file.UploadFile;

@DisplayName("DoodleImagePolicy — 낙서로 받아 줄 파일 판정")
class DoodleImagePolicyTest {

    private static final byte[] PNG_HEADER = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    private static final byte[] JPEG_HEADER = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};

    /** 시그니처 뒤에 아무 내용이나 붙인 파일. 크기만 원하는 만큼 키운다. */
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

    @Test
    @DisplayName("PNG 시그니처로 시작하고 상한 안이면 통과한다")
    void png_는_통과한다() {
        assertThatCode(() -> DoodleImagePolicy.validate(file(PNG_HEADER, "image/png", 30 * 1024)))
                .doesNotThrowAnyException();
    }

    /**
     * Content-Type 은 클라이언트가 말하는 대로 믿는 값이다. image/png 라고 적어 보내면 무엇이든 낙서 자리에 올릴 수 있는지를 못 박는다.
     */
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

    /** 빈 파트는 「낙서를 지웠다」가 아니라 잘못 올린 것이다. 지우기는 DELETE 로만 한다. */
    @Test
    @DisplayName("빈 파일은 거절한다")
    void 빈_파일은_거절한다() {
        assertThatThrownBy(() -> DoodleImagePolicy.validate(file(new byte[0], "image/png", 0)))
                .isInstanceOf(DoodleInvalidImageException.class);
    }

    @Test
    @DisplayName("PNG 시그니처보다 짧은 파일은 거절한다")
    void 시그니처보다_짧으면_거절한다() {
        assertThatThrownBy(() -> DoodleImagePolicy.validate(file(new byte[] {(byte) 0x89, 'P'}, "image/png", 2)))
                .isInstanceOf(DoodleInvalidImageException.class);
    }
}
