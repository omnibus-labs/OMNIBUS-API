package umonaz.omnibus.asset.domain.policy;

import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.file.UploadFile;

public final class AssetImagePolicy {

    private static final String IMAGE_MIME_PREFIX = "image/";

    private static final String SVG_MIME = "image/svg+xml";

    private AssetImagePolicy() {}

    public static void validate(final UploadFile file) {
        if (file.getSize() <= 0) {
            throw new AssetNotImageException();
        }
        final String contentType = file.contentType();
        if (contentType == null || !contentType.startsWith(IMAGE_MIME_PREFIX)) {
            throw new AssetNotImageException();
        }
        if (contentType.startsWith(SVG_MIME)) {
            throw new AssetNotImageException();
        }
    }
}
