package umonaz.omnibus.users.usecase;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.exception.AssetNotImageException;
import umonaz.omnibus.asset.exception.AssetNotOwnedException;
import umonaz.omnibus.asset.port.in.ReleaseAssetService;
import umonaz.omnibus.asset.port.out.AssetLoader;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.in.EditMyProfileService;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class EditMyProfileUseCase implements EditMyProfileService {

    private final UserLoader userLoader;
    private final AssetLoader assetLoader;
    private final ReleaseAssetService releaseAssetService;

    @Override
    @Transactional
    public Users patchProfileImage(final UUID userId, final UUID profileImageAssetId) {
        final Users user = userLoader.loadWithDoorById(userId);
        final Asset previousImage = user.getImage();

        if (Objects.isNull(profileImageAssetId)) {
            user.changeImage(null);
            releaseAssetService.execute(previousImage, userId);
            return user;
        }

        final Asset asset = assetLoader.loadById(profileImageAssetId);
        if (!asset.isUploadedBy(userId)) {
            throw new AssetNotOwnedException();
        }
        if (!asset.isImage()) {
            throw new AssetNotImageException();
        }

        user.changeImage(asset);
        releaseAssetService.execute(previousImage, userId);
        return user;
    }
}
