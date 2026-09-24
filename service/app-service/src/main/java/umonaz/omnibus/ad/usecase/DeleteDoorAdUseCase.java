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

/**
 * 전단지를 지운다.
 *
 * <p>로그인한 사용자면 누구나 지울 수 있다. 내 문이든 피드에서 본 남의 문이든 같다. 다만 <b>보상형 광고를
 * 실제로 봤다는 사실</b>이 있어야 한다. 예전에는 앱이 보낸 {@code rewardedAdCompleted} 를 그대로 믿었는데,
 * 그 값은 앱이 만드는 boolean 이라 광고를 보지 않고도 실을 수 있었다. 이제 {@link RewardedAdVerificationGuard}
 * 가 Google 이 서명해 보낸 SSV 기록을 확인하고 그 리워드를 한 번 쓴다.
 *
 * <p>리워드 확인이 삭제보다 <b>앞</b>이다. 순서를 뒤집으면 이미 지워진 전단지(AD-002)를 만났을 때 리워드가
 * 먼저 소비된다. 같은 트랜잭션이라 결국 되돌아가지만, 「무엇 때문에 실패했는가」를 앱에 알려 주는 코드가
 * 리워드 문제인지 전단지 문제인지에 따라 달라야 한다.
 *
 * <p>차단 관계도 보지 않는다. 차단하면 문 자체가 피드에 뜨지 않아 전단지 id 를 얻을 경로가 없다. 여기서
 * 한 번 더 막으면 「차단당했다」는 사실이 응답 차이로 새어 나간다.
 */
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

    /**
     * 문 주인에게 「전단지 사라짐」을 알린다.
     *
     * <p>수신 설정이 꺼져 있거나 문 주인이 직접 지운 경우에는 발행하지 않는다. 이벤트를 받는 쪽이 아직 없으므로
     * 지금은 아무 일도 일어나지 않지만, 「보낼지 말지」의 판단은 삭제 사실을 아는 이 자리에서 끝내 둔다.
     */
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
