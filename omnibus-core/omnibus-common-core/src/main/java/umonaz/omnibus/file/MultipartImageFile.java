package umonaz.omnibus.file;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;
import umonaz.omnibus.utils.Sha256Generator;

public final class MultipartImageFile implements UploadFile{

    private final MultipartFile file;
    private final String uuidFileName;
    private final String encryptFileName;

    public MultipartImageFile(final MultipartFile file){
        this.file = file;
        this.uuidFileName = UUID.randomUUID().toString().concat(file.getOriginalFilename());
        this.encryptFileName = Sha256Generator.execute(uuidFileName);
    }

    public static MultipartImageFile of(final MultipartFile file){
        return new MultipartImageFile(file);
    }

    @Override
    public String originalFilename() {
        return file.getOriginalFilename();
    }

    @Override
    public String contentType() {
        return file.getContentType();
    }

    @Override
    public long getSize() {
        return file.getSize();
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return file.getInputStream();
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
    public byte[] getBytes() throws IOException {
        return file.getBytes();
    }

}
