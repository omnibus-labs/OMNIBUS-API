package umonaz.omnibus.asset.usecase;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.in.ReleaseAssetService;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.event.DeleteImageEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class ReleaseAssetUseCase implements ReleaseAssetService {

    private final AssetLoader assetLoader;

    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    public void execute(final Asset asset, final UUID ownerId) {
        if (Objects.isNull(asset) || !asset.isUploadedBy(ownerId) || asset.isDeleted()) {
            return;
        }
        if (assetLoader.isReferenced(asset.getId())) {
            return;
        }

        asset.delete();
        eventPublisher.publish(
                DeleteImageEvent.builder().fileName(asset.getFileName()).build());
    }
}
