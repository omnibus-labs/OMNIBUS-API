package umonaz.omnibus.file;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;
import umonaz.omnibus.utils.Sha256Generator;
import umonaz.omnibus.utils.TikaProvider;

/**
 * 업로드된 multipart 파일 한 장.
 *
 * <p>{@link #contentType} 은 요청 헤더가 아니라 파일 내용에서 판정한 값이다. 이 값이 그대로 저장되어 조회 응답의
 * {@code Content-Type} 헤더로 되돌아 나가므로, 클라이언트가 적어 보낸 값을 믿으면 서비스 도메인에서 임의의 문서를 렌더링할 수 있게 된다.
 */
public final class MultipartImageFile implements UploadFile {

    private final String originalFilename;
    private final String contentType;
    private final long size;
    private final byte[] bytes;
    private final String uuidFileName;
    private final String encryptFileName;

    public MultipartImageFile(final MultipartFile file) {
        try {
            this.originalFilename = file.getOriginalFilename();
            this.size = file.getSize();
            this.bytes = file.getBytes();
        } catch (IOException e) {
            throw new IllegalStateException("multipart 파일 읽기 실패", e);
        }
        // 요청 헤더(file.getContentType())가 아니라 파일 내용으로 판정한다.
        this.contentType = TikaProvider.detect(this.bytes);
        this.uuidFileName = UUID.randomUUID().toString().concat(originalFilename);
        this.encryptFileName = Sha256Generator.execute(uuidFileName);
    }

    public static MultipartImageFile of(final MultipartFile file) {
        return new MultipartImageFile(file);
    }

    @Override
    public String originalFilename() {
        return originalFilename;
    }

    @Override
    public String contentType() {
        return contentType;
    }

    @Override
    public long getSize() {
        return size;
    }

    @Override
    public InputStream getInputStream() {
        return new ByteArrayInputStream(bytes);
    }

    @Override
    public String uuidFileName() {
        return uuidFileName;
    }

    @Override
    public String encryptFileName() {
        return encryptFileName;
    }

    @Override
    public byte[] getBytes() {
        return bytes;
    }
}
