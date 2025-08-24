package com.omnibus.utils.assets;

import java.io.IOException;

import org.apache.tika.Tika;
import org.springframework.web.multipart.MultipartFile;

public class TikaUtil {
    private final static Tika tika = new Tika();

    public static boolean isImage(MultipartFile file){
        try {
            String mine = tika.detect(file.getInputStream());
            return mine != null && mine.startsWith("image/");
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return false;
        }

    }
}
