package umonaz.omnibus.doodle.domain.policy;

import java.io.IOException;
import java.util.Arrays;
import umonaz.omnibus.doodle.exception.DoodleInvalidImageException;
import umonaz.omnibus.file.UploadFile;

public final class DoodleImagePolicy {

    public static final long MAX_BYTES = 512 * 1024L;

    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    private DoodleImagePolicy() {}

    public static void validate(final UploadFile image) {
        if (image.getSize() <= 0 || image.getSize() > MAX_BYTES) {
            throw new DoodleInvalidImageException();
        }
        if (!isPng(image)) {
            throw new DoodleInvalidImageException();
        }
    }

    private static boolean isPng(final UploadFile image) {
        try {
            final byte[] bytes = image.getBytes();
            return bytes.length >= PNG_SIGNATURE.length
                    && Arrays.equals(Arrays.copyOf(bytes, PNG_SIGNATURE.length), PNG_SIGNATURE);
        } catch (IOException e) {
            return false;
        }
    }
}
