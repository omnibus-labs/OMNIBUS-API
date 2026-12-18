package umonaz.omnibus.ad.usecase;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.port.in.DeleteDoorAdService;
import umonaz.omnibus.ad.port.out.DoorAdLoader;
import umonaz.omnibus.ad.port.out.DoorAdSaver;
import umonaz.omnibus.ad.validator.RewardedAdVerificationGuard;
import umonaz.omnibus.event.FlyerDeletedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@UseCase
@RequiredArgsConstructor
public class DeleteDoorAdUseCase implements DeleteDoorAdService {

    private final DoorAdLoader doorAdLoader;
    private final DoorAdSaver doorAdSaver;
    private final UserLoader userLoader;
    private final EventPublisher eventPublisher;
    private final RewardedAdVerificationGuard rewardedAdVerificationGuard;

    @Override
    @Transactional
    public DoorAd delete(final UUID doorAdId, final UUID loginUserId, final DoorAdDeleteCommand command) {
        LocalDateTime deletedAt = LocalDateTime.now();

        rewardedAdVerificationGuard.validateAndConsume(
                loginUserId, RewardPurchaseType.DOOR_AD_DELETE, doorAdId, command.rewardTransactionId(), deletedAt);

        DoorAd doorAd = doorAdLoader.loadById(doorAdId);
        Users deletedBy = userLoader.loadById(loginUserId);

        doorAd.delete(deletedBy, command.deleteSource(), deletedAt);

        DoorAd deleted = doorAdSaver.execute(doorAd);

        publishFlyerDeleted(deleted, deletedAt);

        return deleted;
    }

    private void publishFlyerDeleted(final DoorAd doorAd, final LocalDateTime deletedAt) {
        if (doorAd.isDeletedByOwner()) {
            return;
        }
        Users doorOwner = doorAd.getDoorOwner();
        if (Objects.isNull(doorOwner)
                || !Boolean.TRUE.equals(
                        doorOwner.requireSetting().getNotificationSetting().getFlyerDeleted())) {
            return;
        }
        eventPublisher.publish(FlyerDeletedEvent.builder()
                .doorAdId(doorAd.getId())
                .doorId(doorAd.getDoor().getId())
                .doorOwnerUserId(doorOwner.getId())
                .deletedByUserId(doorAd.getDeletedBy().getId())
                .deletedAt(deletedAt)
                .build());
    }
}
