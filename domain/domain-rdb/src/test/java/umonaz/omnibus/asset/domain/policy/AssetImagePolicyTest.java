package umonaz.omnibus.asset.domain.policy;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.file.UploadFile;

@DisplayName("AssetImagePolicy — 자산으로 받아 줄 파일 판정")
class AssetImagePolicyTest {

    private static UploadFile file(final String contentType, final int size) {
        final byte[] bytes = new byte[size];
        return new UploadFile() {
            @Override
            public byte[] getBytes() {
                return bytes;
            }

            @Override
            public String originalFilename() {
                return "asset.png";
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
                return "uuid-asset.png";
            }

            @Override
            public String encryptFileName() {
                return "encrypted-asset";
            }
        };
    }

    @Test
    @DisplayName("이미지는 통과한다")
    void acceptsImage() {
        assertThatCode(() -> AssetImagePolicy.validate(file("image/png", 128))).doesNotThrowAnyException();
        assertThatCode(() -> AssetImagePolicy.validate(file("image/jpeg", 128))).doesNotThrowAnyException();
        assertThatCode(() -> AssetImagePolicy.validate(file("image/gif", 128))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("문서로 판정된 파일은 거절한다")
    void rejectsDocument() {
        assertThatThrownBy(() -> AssetImagePolicy.validate(file("text/html", 128)))
                .isInstanceOf(AssetNotImageException.class);
        assertThatThrownBy(() -> AssetImagePolicy.validate(file("application/pdf", 128)))
                .isInstanceOf(AssetNotImageException.class);
    }

    @Test
    @DisplayName("판정하지 못한 파일은 거절한다")
    void rejectsUnknown() {
        assertThatThrownBy(() -> AssetImagePolicy.validate(file("application/octet-stream", 128)))
                .isInstanceOf(AssetNotImageException.class);
        assertThatThrownBy(() -> AssetImagePolicy.validate(file(null, 128))).isInstanceOf(AssetNotImageException.class);
    }

    @Test
    @DisplayName("빈 파일은 거절한다")
    void rejectsEmpty() {
        assertThatThrownBy(() -> AssetImagePolicy.validate(file("image/png", 0)))
                .isInstanceOf(AssetNotImageException.class);
    }

    @Test
    @DisplayName("SVG 는 이미지로 판정돼도 거절한다 — 스크립트를 품을 수 있다")
    void rejectsSvg() {
        assertThatThrownBy(() -> AssetImagePolicy.validate(file("image/svg+xml", 128)))
                .isInstanceOf(AssetNotImageException.class);
    }
}
