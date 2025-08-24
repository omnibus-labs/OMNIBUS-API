package com.omnibus.utils.assets;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.omnibus.dto.assets.AssetsRequest;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AssetsUtil {
    private final static String FILE_PATH = File.separator + "omnibus-assets" + File.separator;

    public static String getPath(final MultipartFile file,final HttpServletRequest request){
        String basicUrl = request.getRequestURL().toString().replace(request.getRequestURI(), "");
        if(TikaUtil.isImage(file)){
            return basicUrl.concat("/assets/");
        }
        
        return basicUrl.concat("/assets/streaming/");
    }
    
    public static StreamingResponseBody streaming(final String uuidFileName){
        try{
            Path path = Paths.get(FILE_PATH).resolve(uuidFileName);
            
            InputStream is = new FileInputStream(path.toFile());

            return os ->{
                streamingData(is, os);
            };
        }
        catch(Exception exception){
            exception.printStackTrace();
            throw new UnsupportedOperationException("구현중입니다!");
        }
    }

    private static void streamingData(InputStream is, OutputStream os) throws IOException{
        byte[] data = new byte[2048];
        int read = 0;
        while((read = is.read(data)) > 0 ){
            os.write(data, 0, read);
        }
    }

    public static void save(final AssetsRequest assetsRequest){
        log.info(FILE_PATH);
        try{
            Path path = Paths.get(FILE_PATH);

            if(!Files.exists(path)){
                Files.createDirectories(path);
            }

            Path filePath = Paths.get(FILE_PATH).resolve(assetsRequest.getUuidFileName());
            
            assetsRequest.getFile().transferTo(filePath);
        }
        catch(Exception exception){
            throw new UnsupportedOperationException("아직 구현중입니다.");
        }
    }

    public static Optional<byte[]> load(final String uuidFileName){
        try{
            Path path = Paths.get(FILE_PATH).resolve(uuidFileName);
            
            return Optional.of(Files.readAllBytes(path));
        }
        catch(Exception exception){
            exception.printStackTrace();
            return Optional.empty();
        }
    }

}
