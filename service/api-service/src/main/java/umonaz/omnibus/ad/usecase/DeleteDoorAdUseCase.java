package umonaz.omnibus.ad.usecase;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.port.in.DeleteDoorAdService;
import umonaz.omnibus.ad.port.out.DoorAdLoader;
import umonaz.omnibus.ad.port.out.DoorAdSaver;
import umonaz.omnibus.event.FlyerDeletedEvent;
import umonaz.omnibus.event.publisher.EventPublisher;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

/**
 * 전단지를 지운다.
 *
 * <p>로그인한 사용자면 누구나 지울 수 있다. 내 문이든 피드에서 본 남의 문이든 같다. 앱은 보상형 광고를 끝까지
 * 본 뒤에 이 API 를 부르지만, 서버는 그 사실을 검증하지 않는다. AdMob SSV 를 붙이기 전에는 검증할 수단이
 * 없고, 검증하는 척하면 광고를 실제로 본 사용자만 막히기 때문이다. SSV 가 붙으면 rewardToken 검증이 여기
 * 앞에 들어온다.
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

    @Override
    @Transactional
    public DoorAd delete(final UUID doorAdId, final UUID loginUserId, final DeleteSource deleteSource) {
        DoorAd doorAd = doorAdLoader.loadById(doorAdId);
        Users deletedBy = userLoader.loadById(loginUserId);

        LocalDateTime deletedAt = LocalDateTime.now();
        doorAd.delete(deletedBy, deleteSource, deletedAt);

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
