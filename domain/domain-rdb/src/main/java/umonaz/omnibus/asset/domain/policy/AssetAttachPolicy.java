package umonaz.omnibus.asset.domain.policy;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.asset.exception.AssetNotOwnedException;

public final class AssetAttachPolicy {

    private AssetAttachPolicy() {}

    public static List<Asset> validateOwnedImages(final List<Asset> assets, final UUID userId) {
        for (Asset asset : assets) {
            if (!asset.isUploadedBy(userId)) {
                throw new AssetNotOwnedException();
            }
            if (!asset.isImage()) {
                throw new AssetNotImageException();
            }
        }

        return assets;
    }
}
