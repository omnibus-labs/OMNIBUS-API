package umonaz.omnibus.asset.facade;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.policy.AssetImagePolicy;
import umonaz.omnibus.asset.port.in.GetAssetService;
import umonaz.omnibus.asset.port.in.GetImageService;
import umonaz.omnibus.asset.port.in.RegisterAssetService;
import umonaz.omnibus.asset.service.AssetService;
import umonaz.omnibus.event.CreateImageEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.StorageQuotaExceededException;
import umonaz.omnibus.users.port.in.GetUserService;

@Service
@RequiredArgsConstructor
public class AssetFacade implements AssetService {

    // service
    private final GetAssetService getAssetService;

    private final RegisterAssetService registerAssetService;

    private final GetImageService getImageService;

    private final GetUserService getUserService;

    // event publisher
    private final EventPublisher eventPublisher;

    @Override
    public Asset createAsset(AssetCommand assetCommmand) {
        AssetImagePolicy.validate(assetCommmand.file());
        verifyStorageQuota(assetCommmand);

        Asset creationAsset = registerAssetService.execute(assetCommmand.toEntity());

        eventPublisher.publish(
                CreateImageEvent.builder().image(assetCommmand.file()).build());

        return creationAsset;
    }

    private void verifyStorageQuota(final AssetCommand assetCommmand) {
        final Users uploader = getUserService.execute(assetCommmand.uploaderId());
        final long usedStorage = getAssetService.sumUsedStorage(uploader.getId());
        final long requiredBytes = assetCommmand.file().getSize();

        if (usedStorage + requiredBytes > uploader.totalStorageOrDefault()) {
            throw new StorageQuotaExceededException(usedStorage, uploader.totalStorageOrDefault(), requiredBytes);
        }
    }

    @Override
    public StreamingResponseBody findImage(Asset imageDetail) {
        return getImageService.execute(imageDetail);
    }

    @Override
    public Asset findAsset(String encryptFileName) {
        return getImageService.execute(encryptFileName);
    }

    @Override
    public List<Asset> findAssets(final UUID uploaderId) {
        return getAssetService.findUploadedBy(uploaderId);
    }
}
