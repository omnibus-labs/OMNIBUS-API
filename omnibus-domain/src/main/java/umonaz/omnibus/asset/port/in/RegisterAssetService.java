package umonaz.omnibus.asset.port.in;

import umonaz.omnibus.asset.domain.model.Asset;

public interface RegisterAssetService {

    public Asset execute( final Asset asset );
} 
