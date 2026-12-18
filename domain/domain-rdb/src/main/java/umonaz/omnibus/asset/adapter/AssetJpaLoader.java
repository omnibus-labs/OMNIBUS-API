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
import umonaz.omnibus.door.repository.DoorRepository;
import umonaz.omnibus.secrets.repository.SecretsRepository;
import umonaz.omnibus.timeline.repository.TimeLineRepository;
import umonaz.omnibus.users.repository.UserRepository;

@Loader
@RequiredArgsConstructor
public class AssetJpaLoader implements AssetLoader {

    // repository
    private final AssetRepository assetRepository;

    private final UserRepository userRepository;

    private final TimeLineRepository timeLineRepository;

    private final SecretsRepository secretsRepository;

    private final DoorRepository doorRepository;

    @Override
    public List<Asset> loadByUploaderId(final UUID uploaderId) {
        return assetRepository.findAllByUploaderIdAndDeletedAtIsNull(uploaderId);
    }

    @Override
    public Asset loadByEncryptFileName(String encryptFileName) {
        return assetRepository
                .findByEncryptFileNameAndDeletedAtIsNull(encryptFileName)
                .orElseThrow(AssetNotFoundException::new);
    }

    @Override
    public Asset loadById(UUID id) {
        return assetRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(AssetNotFoundException::new);
    }

    @Override
    public List<Asset> loadByIds(Collection<UUID> ids) {
        return assetRepository.findByIdIn(ids);
    }

    @Override
    public long sumFileSizeByUploaderId(UUID uploaderId) {
        return assetRepository.sumFileSizeByUploaderId(uploaderId);
    }

    @Override
    public boolean isReferenced(final UUID assetId) {
        return userRepository.existsByImage_Id(assetId)
                || timeLineRepository.existsByImages_Id(assetId)
                || secretsRepository.existsByImages_Id(assetId)
                || doorRepository.existsByDoodleImage_Id(assetId);
    }
}
