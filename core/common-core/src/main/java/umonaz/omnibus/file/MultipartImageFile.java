package umonaz.omnibus.file;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;
import umonaz.omnibus.utils.Sha256Generator;
import umonaz.omnibus.utils.TikaProvider;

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
        this.contentType = TikaProvider.detect(this.bytes);
        this.uuidFileName = UUID.randomUUID().toString();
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
