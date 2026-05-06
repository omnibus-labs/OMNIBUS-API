package umonaz.omnibus.asset.port.in;

import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import umonaz.omnibus.asset.domain.model.Asset;

public interface GetImageService {

    public Asset execute(String encryptFileName );

    public StreamingResponseBody execute( final Asset imageDetail );
    
} 
