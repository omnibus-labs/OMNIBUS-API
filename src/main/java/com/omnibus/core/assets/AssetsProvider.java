package com.omnibus.core.assets;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.omnibus.presentation.rest.assets.dto.AssetsRequest;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AssetsProvider {
    private final static String FILE_PATH = File.separator + "omnibus-assets" + File.separator;

    public static String getPath(final MultipartFile file,final HttpServletRequest request){
        String basicUrl = request.getRequestURL().toString().replace(request.getRequestURI(), "");
        if(TikaProvider.isImage(file)){
            return basicUrl.concat("/assets/");
        }
        
        return basicUrl.concat("/assets/streaming/");
    }
    
    public static StreamingResponseBody streaming(final String uuidFileName) throws IOException{
            Path path = Paths.get(FILE_PATH).resolve(uuidFileName);
            
            InputStream is = new FileInputStream(path.toFile());

            return os ->{
                streamingData(is, os);
            };
    }

    private static void streamingData(InputStream is, OutputStream os) throws IOException{
        byte[] data = new byte[2048];
        int read = 0;
        while((read = is.read(data)) > 0 ){
            os.write(data, 0, read);
        }
    }

    public static void save(final AssetsRequest assetsRequest) throws IOException{
            Path path = Paths.get(FILE_PATH);

            if(!Files.exists(path)){
                Files.createDirectories(path);
            }

            Path filePath = Paths.get(FILE_PATH).resolve(assetsRequest.getUuidFileName());
            
            assetsRequest.getFile().transferTo(filePath);
    }

    public static byte[] load(final String uuidFileName) throws IOException{
            Path path = Paths.get(FILE_PATH).resolve(uuidFileName);
            
            return Files.readAllBytes(path);
    }

}
