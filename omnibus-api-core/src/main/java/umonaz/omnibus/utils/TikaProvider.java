package umonaz.omnibus.utils;

import java.io.IOException;
import org.apache.tika.Tika;

import umonaz.omnibus.utils.file.UploadFile;

public class TikaProvider {
    private final static Tika tika = new Tika();

    public static boolean isImage(UploadFile file){
        try {
            String mine = tika.detect(file.getInputStream());
            return mine != null && mine.startsWith("image/");
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

    }
}
