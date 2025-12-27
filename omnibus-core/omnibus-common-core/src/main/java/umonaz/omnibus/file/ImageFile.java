package umonaz.omnibus.file;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import umonaz.omnibus.utils.Sha256Generator;

public final class ImageFile implements UploadFile{

    private final Resource resource;
    private final String uuidFileName;
    private final String encryptFileName;

    public ImageFile(final Resource resource){
        this.resource = resource;
        this.uuidFileName = UUID.randomUUID().toString().concat(resource.getFilename());
        this.encryptFileName = Sha256Generator.execute(uuidFileName);
    }

    public static ImageFile of(final Resource resource){
        return new ImageFile(resource);
    }

    @Override
    public String originalFilename() {
        return resource.getFilename();
    }

    @Override
    public String contentType() {
        return MediaTypeFactory.getMediaType(resource)
                        .map(mediaType -> mediaType.toString())
                        .orElse( MediaType.APPLICATION_OCTET_STREAM_VALUE );
    }

    @Override
    public long getSize() {
        try {
            return resource.contentLength();
        } catch (IOException e) {
            e.printStackTrace();
            throw new IllegalStateException("Cannot determine file size");
        }
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return resource.getInputStream();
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
        return resource.getInputStream().readAllBytes();
    }

}
