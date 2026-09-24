package umonaz.omnibus.asset.usecase;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.in.GetAssetService;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class GetAssetUseCase implements GetAssetService {

    private final AssetLoader assetLoader;

    @Override
    @Transactional(readOnly = true)
    public List<Asset> findUploadedBy(final UUID uploaderId) {
        return assetLoader.loadByUploaderId(uploaderId);
    }

    @Override
    @Transactional(readOnly = true)
    public Asset execute(final UUID id) {
        return assetLoader.loadById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Asset> execute(final Collection<UUID> ids) {
        return assetLoader.loadByIds(ids);
    }

    @Override
    @Transactional(readOnly = true)
    public Asset execute(String encryptFileName) {
        return assetLoader.loadByEncryptFileName(encryptFileName);
    }

    @Override
    @Transactional(readOnly = true)
    public long sumUsedStorage(final UUID uploaderId) {
        return assetLoader.sumFileSizeByUploaderId(uploaderId);
    }
}
