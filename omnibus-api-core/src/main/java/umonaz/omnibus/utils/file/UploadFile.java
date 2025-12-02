package umonaz.omnibus.utils.file;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

public interface UploadFile{
    String originalFilename();

    String contentType();

    long getSize();

    InputStream getInputStream() throws IOException;

    void transferTo(Path dest) throws IOException, IllegalStateException;

    String uuidFileName();

    String encryptFileName();

    String basicUrl();
} 
