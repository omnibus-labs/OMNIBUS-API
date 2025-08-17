package com.omnibus.utils;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import com.omnibus.dto.assets.AssetsRequest;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AssetsUtil {
    private final static String FILE_PATH = File.separator + "omnibus-assets" + File.separator;

    public static String getPath(final HttpServletRequest request){
        return request.getRequestURL().toString().replace(request.getRequestURI(), "").concat("/assets/");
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
