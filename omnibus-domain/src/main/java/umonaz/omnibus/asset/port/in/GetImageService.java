package umonaz.omnibus.asset.port.in;

import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

public interface GetImageService {

    public StreamingResponseBody execute( final String encryptFileName );
    
} 
