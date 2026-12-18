package umonaz.omnibus.utils;

import org.apache.tika.Tika;

public final class TikaProvider {

    private static final Tika TIKA = new Tika();

    public static final String UNKNOWN_MIME = "application/octet-stream";

    private TikaProvider() {}

    public static String detect(final byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return UNKNOWN_MIME;
        }
        final String detected = TIKA.detect(bytes);
        return detected == null ? UNKNOWN_MIME : detected;
    }
}
