package umonaz.omnibus.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import umonaz.omnibus.exception.EncryptionFailedException;

public class Sha256Generator {

    public static String execute(final String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.reset();

            byte[] bytes = md.digest(data.getBytes(StandardCharsets.UTF_8));

            StringBuffer sb = new StringBuffer();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();
        } catch (Exception exception) {
            throw new EncryptionFailedException();
        }
    }
}
