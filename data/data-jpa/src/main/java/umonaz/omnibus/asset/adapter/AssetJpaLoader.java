package umonaz.omnibus.asset.adapter;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotFoundException;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.asset.repository.AssetRepository;
import umonaz.omnibus.data.annotation.Loader;

@Loader
@RequiredArgsConstructor
public class AssetJpaLoader implements AssetLoader {

    // repository
    private final AssetRepository assetRepository;

    @Override
    public List<Asset> load() {
        return assetRepository.findAll();
    }

    @Override
    public Asset loadByEncryptFileName(String encryptFileName) {
        return assetRepository.findByEncryptFileName(encryptFileName).orElseThrow(AssetNotFoundException::new);
    }

    @Override
    public Asset loadById(UUID id) {
        return assetRepository.findById(id).orElseThrow(AssetNotFoundException::new);
    }

    @Override
    public List<Asset> loadByIds(Collection<UUID> ids) {
        return assetRepository.findByIdIn(ids);
    }

    @Override
    public long sumFileSizeByUploaderId(UUID uploaderId) {
        return assetRepository.sumFileSizeByUploaderId(uploaderId);
    }
}
