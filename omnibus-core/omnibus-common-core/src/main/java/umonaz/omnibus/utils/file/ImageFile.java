package umonaz.omnibus.utils.file;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import umonaz.omnibus.utils.Sha256Generator;

public class ImageFile implements UploadFile{

    private final MultipartFile file;
    private final String uuidFileName;
    private final String encryptFileName;

    public ImageFile(final MultipartFile file){
        this.file = file;
        this.uuidFileName = UUID.randomUUID().toString().concat(file.getOriginalFilename());
        this.encryptFileName = Sha256Generator.execute(uuidFileName);
    }

    public static ImageFile of(final MultipartFile file){
        return new ImageFile(file);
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
    public void transferTo(Path dest) throws IOException, IllegalStateException {
        file.transferTo(dest);
    }

    @Override
    public String uuidFileName() {
        return uuidFileName;
    }
    

    @Override
    public String basicUrl() {
        return ServletUriComponentsBuilder.fromCurrentRequestUri()
                                          .replacePath(null)
                                          .build()
                                          .toUriString();
    }

    @Override
    public String encryptFileName() {
        return encryptFileName;
    }

    

}
