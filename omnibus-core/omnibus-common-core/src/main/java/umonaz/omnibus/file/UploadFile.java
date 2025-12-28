package umonaz.omnibus.file;

import java.io.IOException;
import java.io.InputStream;

public interface UploadFile{

    byte[] getBytes() throws IOException;
    
    String originalFilename();

    String contentType();

    long getSize();

    InputStream getInputStream() throws IOException;

    String uuidFileName();

    String encryptFileName();
} 
