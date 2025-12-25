package umonaz.omnibus.asset.port.in;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.asset.domain.model.Asset;

public interface GetAssetService {

    public List<Asset> execute();

    public Asset execute( final UUID id );

    public Asset execute( final String encryptFileName );
    
    public List<Asset> execute( final Collection<UUID> ids );
} 
