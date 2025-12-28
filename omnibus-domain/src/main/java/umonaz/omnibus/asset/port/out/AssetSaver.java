package umonaz.omnibus.asset.port.out;

import umonaz.omnibus.asset.domain.model.Asset;

public interface AssetSaver {

    public Asset execute(final Asset asset);

}
