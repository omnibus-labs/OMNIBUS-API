package umonaz.omnibus.asset.service;

import umonaz.omnibus.asset.domain.command.AssetCommmand;
import umonaz.omnibus.asset.domain.model.Asset;

public interface AssetService {

    public Asset createAsset( final AssetCommmand assetCommmand );

    public Asset findAsset( final String encryptFileName );

} 