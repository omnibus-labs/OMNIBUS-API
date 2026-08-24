package umonaz.omnibus.asset.facade;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.asset.domain.model.Asset;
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

    /**
     * 자산 업로드.
     *
     * <p>한도 검사는 저장 전에 한다. 스토리지에 올린 뒤 거절하면 주인 없는 파일이 남는다.
     *
     * <p>기준값은 users.used_storage 가 아니라 asset 합계다. 카운터는 삭제 회수를 한 번만 놓쳐도 영구히 어긋나지만, 합계는 그럴 수 없다.
     */
    @Override
    public Asset createAsset(AssetCommand assetCommmand) {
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
    public List<Asset> findAssets() {
        return getAssetService.execute();
    }
}
