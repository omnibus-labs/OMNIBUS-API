package umonaz.omnibus.file;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

@DisplayName("MultipartImageFile — 업로드 파일의 MIME 판정")
class MultipartImageFileTest {

    private static byte[] png() throws IOException {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB), "png", out);
        return out.toByteArray();
    }

    @Test
    @DisplayName("실제 PNG 는 요청 헤더가 무엇이든 image/png 로 판정된다")
    void detectsPngRegardlessOfDeclaredHeader() throws IOException {
        // 클라이언트가 헤더에 거짓을 적어 보낸 상황
        final MultipartImageFile file =
                MultipartImageFile.of(new MockMultipartFile("file", "a.png", "application/pdf", png()));

        assertThat(file.contentType()).isEqualTo("image/png");
    }

    /**
     * 이 검증이 깨지면 저장형 XSS 가 되살아난다.
     *
     * <p>저장된 content_type 은 조회 응답의 헤더로 그대로 나간다. 클라이언트가 적어 보낸 {@code text/html} 이 저장되면 서비스 도메인에서
     * 문서가 렌더링되고, 세션 쿠키가 같은 도메인에 있으므로 그대로 계정 탈취로 이어진다.
     */
    @Test
    @DisplayName("text/html 을 적어 보낸 스크립트 파일은 헤더를 믿지 않고 내용으로 판정한다")
    void doesNotTrustDeclaredHtmlContentType() {
        final byte[] script = "<script>alert(document.cookie)</script>".getBytes();

        final MultipartImageFile file =
                MultipartImageFile.of(new MockMultipartFile("file", "xss.png", "text/html", script));

        assertThat(file.contentType()).doesNotStartWith("image/");
        assertThat(file.contentType()).isNotEqualTo("text/html");
    }

    @Test
    @DisplayName("빈 파일은 판정 불가로 떨어져 이미지가 되지 못한다")
    void emptyFileIsNotImage() {
        final MultipartImageFile file =
                MultipartImageFile.of(new MockMultipartFile("file", "empty.png", "image/png", new byte[0]));

        assertThat(file.contentType()).doesNotStartWith("image/");
    }

    /**
     * {@code uuidFileName} 은 그대로 S3 오브젝트 키가 된다({@code AssetWorker.uploadImage}).
     *
     * <p>여기에 클라이언트가 보낸 파일명이 섞이면 구분자로 버킷 안 임의 프리픽스에 객체를 만들 수 있고,
     * 219자를 넘는 이름은 {@code asset.file_name}({@code varchar(255)}) 저장을 깨뜨린다.
     */
    @Test
    @DisplayName("저장 키에 클라이언트가 보낸 파일명을 섞지 않는다")
    void storageKeyExcludesClientFilename() throws IOException {
        final MultipartImageFile file =
                MultipartImageFile.of(new MockMultipartFile("file", "../../etc/passwd.png", "image/png", png()));

        assertThat(file.uuidFileName())
                .doesNotContain("passwd")
                .doesNotContain("/")
                .doesNotContain("..");
    }

    @Test
    @DisplayName("저장 키가 길이 36의 UUID 한 개다 — 이름 길이로 컬럼을 넘길 수 없다")
    void storageKeyIsBoundedUuid() throws IOException {
        final String longName = "a".repeat(300) + ".png";

        final MultipartImageFile file =
                MultipartImageFile.of(new MockMultipartFile("file", longName, "image/png", png()));

        assertThat(file.uuidFileName()).hasSize(36);
        assertThatCode(() -> UUID.fromString(file.uuidFileName())).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("같은 파일을 두 번 올려도 키가 겹치지 않는다")
    void storageKeyIsUniquePerUpload() throws IOException {
        final byte[] same = png();

        final MultipartImageFile first =
                MultipartImageFile.of(new MockMultipartFile("file", "a.png", "image/png", same));
        final MultipartImageFile second =
                MultipartImageFile.of(new MockMultipartFile("file", "a.png", "image/png", same));

        assertThat(first.uuidFileName()).isNotEqualTo(second.uuidFileName());
        assertThat(first.encryptFileName()).isNotEqualTo(second.encryptFileName());
    }

    /** 원본 파일명 자체는 표시용으로 남는다. 키에서 뺐을 뿐 값을 버린 것이 아니다. */
    @Test
    @DisplayName("원본 파일명은 그대로 읽을 수 있다")
    void keepsOriginalFilename() throws IOException {
        final MultipartImageFile file =
                MultipartImageFile.of(new MockMultipartFile("file", "profile.png", "image/png", png()));

        assertThat(file.originalFilename()).isEqualTo("profile.png");
    }
}
