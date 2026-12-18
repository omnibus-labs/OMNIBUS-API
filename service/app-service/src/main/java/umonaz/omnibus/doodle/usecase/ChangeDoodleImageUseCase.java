package umonaz.omnibus.doodle.usecase;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.asset.domain.command.AssetCommand;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.port.in.ReleaseAssetService;
import umonaz.omnibus.asset.service.AssetService;
import umonaz.omnibus.doodle.domain.command.DoodleImageCommand;
import umonaz.omnibus.doodle.domain.policy.DoodleImagePolicy;
import umonaz.omnibus.doodle.exception.DoodleBlockedException;
import umonaz.omnibus.doodle.port.in.DeleteDoodleImageService;
import umonaz.omnibus.doodle.port.in.SaveDoodleImageService;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.port.out.DoorLoader;
import umonaz.omnibus.notification.service.DoorActivityNotifier;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.userblock.repository.UserBlockRepository;
import umonaz.omnibus.users.domain.model.entity.Users;

@UseCase
@RequiredArgsConstructor
public class ChangeDoodleImageUseCase implements SaveDoodleImageService, DeleteDoodleImageService {

    private final DoorLoader doorLoader;

    private final AssetService assetService;

    private final ReleaseAssetService releaseAssetService;

    private final UserBlockRepository userBlockRepository;

    private final DoorActivityNotifier doorActivityNotifier;

    private final RewardedAdVerificationGuard rewardedAdVerificationGuard;

    @Value("${asset.full-url}")
    private String assetFullUrl;

    @Override
    @Transactional
    public Asset execute(final DoodleImageCommand doodleImageCommand) {
        DoodleImagePolicy.validate(doodleImageCommand.image());

        final Door door = doorLoader.loadById(doodleImageCommand.doorId());

        verifyNotBlocked(door, doodleImageCommand.uploaderId());

        consumeRewardForFeedDoodle(door, doodleImageCommand.uploaderId());

        final Asset uploaded = assetService.createAsset(AssetCommand.builder()
                .file(doodleImageCommand.image())
                .prefixPath(assetFullUrl)
                .uploaderId(doodleImageCommand.uploaderId())
                .build());

        release(door.changeDoodleImage(uploaded));

        notifyDoorOwner(door, doodleImageCommand.uploaderId(), uploaded.getId());

        return uploaded;
    }

    private void consumeRewardForFeedDoodle(final Door door, final UUID uploaderId) {
        final Users owner = door.getUser();

        if (Objects.isNull(owner) || owner.getId().equals(uploaderId)) {
            return;
        }

        rewardedAdVerificationGuard.validateAndConsume(
                uploaderId, RewardPurchaseType.DOODLE, owner.getId(), LocalDateTime.now());
    }

    private void notifyDoorOwner(final Door door, final UUID uploaderId, final UUID doodleAssetId) {
        final Users owner = door.getUser();
        doorActivityNotifier.notifyDoodle(Objects.isNull(owner) ? null : owner.getId(), uploaderId, doodleAssetId);
    }

    @Override
    @Transactional
    public void execute(final UUID doorId) {
        release(doorLoader.loadById(doorId).changeDoodleImage(null));
    }

    private void verifyNotBlocked(final Door door, final UUID uploaderId) {
        final Users owner = door.getUser();

        if (Objects.isNull(owner) || owner.getId().equals(uploaderId)) {
            return;
        }

        if (userBlockRepository.existsByBlockerIdAndBlockedId(owner.getId(), uploaderId)
                || userBlockRepository.existsByBlockerIdAndBlockedId(uploaderId, owner.getId())) {
            throw new DoodleBlockedException();
        }
    }

    private void release(final Asset previous) {
        if (Objects.isNull(previous)) {
            return;
        }
        releaseAssetService.execute(previous, previous.getUploaderId());
    }
}
