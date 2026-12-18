package umonaz.omnibus.asset.port.in;

import java.util.UUID;
import umonaz.omnibus.asset.domain.model.Asset;

public interface ReleaseAssetService {

    void execute(final Asset asset, final UUID ownerId);
}
