package umonaz.omnibus.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import lombok.extern.slf4j.Slf4j;
import umonaz.omnibus.utils.file.UploadFile;


@Slf4j
public class FileManageMent {
    private final static String FILE_PATH = File.separator + "omnibus-assets" + File.separator;

    public static String getPath(final UploadFile file){
        if(TikaProvider.isImage(file)){
            return file.basicUrl().concat("/assets/");
        }
        
        return file.basicUrl().concat("/assets/streaming/");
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

    public static void save(final UploadFile uploadFile) throws IOException{
            Path path = Paths.get(FILE_PATH);

            if(!Files.exists(path)){
                Files.createDirectories(path);
            }

            Path filePath = Paths.get(FILE_PATH).resolve(uploadFile.uuidFileName());
            
            uploadFile.transferTo(filePath);
    }

    public static byte[] load(final String uuidFileName) throws IOException{
            Path path = Paths.get(FILE_PATH).resolve(uuidFileName);
            
            return Files.readAllBytes(path);
    }

}
