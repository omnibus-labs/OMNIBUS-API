package umonaz.omnibus.asset.port.out;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import umonaz.omnibus.asset.domain.model.Asset;

public interface AssetLoader {

    public List<Asset> load();

    public Asset loadById(final UUID id);

    public Asset loadByEncryptFileName( final String encryptFileName );

    public List<Asset> loadByIds(final Collection<UUID> ids);

}
