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

/**
 * 문에 붙은 낙서 PNG 를 갈아 끼운다. 저장과 삭제가 한 클래스에 있다.
 *
 * <p>둘이 하는 일이 「문의 낙서 자산을 다른 것으로 바꾸고, 떼어 낸 자산을 회수에 넘긴다」로 같고
 * 삭제는 그 자리에 아무것도 넣지 않는 경우일 뿐이다. 나누어 두면 회수 처리가 두 곳에 생기는데, 한쪽만
 * 고치면 지운 낙서 파일이 스토리지에 그대로 남는 식으로 조용히 어긋난다.
 *
 * <p>피드 낙서(남의 문)와 MY DOOR 낙서(내 문)도 이 클래스를 함께 지난다. 오픈 베타 동안 피드 낙서만
 * 보상형 광고 리워드를 한 번 쓰며, 둘을 가르는 것은 요청이 아니라 「올린 사람이 문 주인인가」다 —
 * {@link #consumeRewardForFeedDoodle} 참고.
 */
@UseCase
@RequiredArgsConstructor
public class ChangeDoodleImageUseCase implements SaveDoodleImageService, DeleteDoodleImageService {

    private final DoorLoader doorLoader;

    private final AssetService assetService;

    private final ReleaseAssetService releaseAssetService;

    private final UserBlockRepository userBlockRepository;

    private final DoorActivityNotifier doorActivityNotifier;

    private final RewardedAdVerificationGuard rewardedAdVerificationGuard;

    /** 자산 URL 앞에 붙는 경로. 프로필 이미지와 같은 값을 써야 앱이 낙서만 다른 규칙으로 조립하지 않는다. */
    @Value("${asset.full-url}")
    private String assetFullUrl;

    /**
     * 문의 낙서를 올라온 PNG 한 장으로 갈아 끼운다.
     *
     * <p>순서가 중요하다. 파일을 먼저 검사하고, 문을 읽고, 그릴 자격을 확인한 뒤에 새 자산을 만들고,
     * 마지막으로 이전 자산을 떼어 낸다. 검사를 뒤로 미루면 거절할 요청이 이미 스토리지에 파일을 하나
     * 남긴 뒤가 되고, 이전 자산을 먼저 지우면 새 저장이 실패했을 때 낙서가 통째로 사라진다.
     */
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

    /**
     * 피드 낙서면 보상형 광고 리워드를 한 번 쓴다.
     *
     * <p><b>유료인지 무료인지를 요청이 아니라 문이 가른다.</b> MY DOOR 낙서({@code POST /api/mydoor/doodles})는
     * 내 문에 그리는 것이라 무료이고, 피드 낙서({@code POST /api/doodles/&#123;doorId&#125;})는 남의 문에 그리는 것이라
     * 유료다. 두 경로가 이 클래스를 함께 지나므로 「올린 사람이 문 주인인가」로 나눈다. 요청에 유료 여부를 실어
     * 받으면 앱이 그 값을 false 로 보내 무료로 만들 수 있는데, 문 주인은 서버만 안다.
     *
     * <p>주인이 없는 문(온보딩이 끝나지 않은 사용자의 MY DOOR)도 무료다. 리워드를 묶을 대상이 없어 앱이
     * {@code custom_data} 를 채울 수 없고, 여기서 막으면 그 사용자의 낙서가 통째로 막힌다. {@link #verifyNotBlocked}
     * 가 같은 이유로 같은 두 경우를 통과시킨다.
     *
     * <p>자산을 만들기 <b>전</b>에 확인한다. 뒤로 미루면 거절할 요청이 이미 스토리지에 파일을 하나 남긴 뒤가 된다.
     */
    private void consumeRewardForFeedDoodle(final Door door, final UUID uploaderId) {
        final Users owner = door.getUser();

        if (Objects.isNull(owner) || owner.getId().equals(uploaderId)) {
            return;
        }

        rewardedAdVerificationGuard.validateAndConsume(
                uploaderId, RewardPurchaseType.DOODLE, owner.getId(), LocalDateTime.now());
    }

    /**
     * 문 주인의 알림함에 낙서를 남겼다고 적는다.
     *
     * <p>자산을 만든 <b>뒤에</b> 부른다. 알림의 관련 id 가 저장된 낙서 이미지 id 라, 앞에서 부르면 딥링크가 가리킬
     * 대상이 아직 없다. 같은 트랜잭션이므로 뒤에 부른다고 알림만 남는 경우는 없다.
     *
     * <p>MY DOOR 경로는 문 주인과 올린 사람이 같아 {@code DoorActivityNotifier} 가 그대로 건너뛴다. 주인이 없는
     * 문도 마찬가지다.
     */
    private void notifyDoorOwner(final Door door, final UUID uploaderId, final UUID doodleAssetId) {
        final Users owner = door.getUser();
        doorActivityNotifier.notifyDoodle(Objects.isNull(owner) ? null : owner.getId(), uploaderId, doodleAssetId);
    }

    /** 낙서를 통째로 지운다. 낙서가 없는 문에 불러도 아무 일도 하지 않는다. */
    @Override
    @Transactional
    public void execute(final UUID doorId) {
        release(doorLoader.loadById(doorId).changeDoodleImage(null));
    }

    /**
     * 이 문에 낙서할 자격이 있는지 확인한다.
     *
     * <p>피드 낙서는 남의 문에 그리는 것이 정상이라 「문 주인 == 올린 사람」을 요구할 수 없다. 그래서
     * 막을 것은 소유가 아니라 <b>차단</b>이다. 차단은 어느 쪽이 걸었든 접촉을 끊기로 되어 있고,
     * 검색({@code UserRepository.searchUsers})과 피드({@code findFeedCandidates})가 이미 양방향으로
     * 가리고 있다. 낙서만 빠져 있으면 차단한 상대가 문 앞에 계속 나타나므로 같은 규칙을 여기에 맞춘다.
     *
     * <p>저장과 삭제 두 경로가 모두 이 클래스를 지나므로 검사를 여기 한 곳에 둔다. MY DOOR 경로는
     * 문 주인과 올린 사람이 같아 자기 자신과의 차단을 묻게 되는데, 자기 차단은 {@code SelfUserBlockException}
     * 으로 애초에 만들어질 수 없어 항상 통과한다.
     *
     * <p>주인이 없는 문은 통과시킨다. 보호할 사람이 없는 문이고, 여기서 막으면 온보딩이 끝나지 않은
     * 사용자의 MY DOOR 낙서가 함께 막힌다.
     */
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

    /**
     * 떼어 낸 자산을 회수에 넘긴다.
     *
     * <p>여기서 직접 지우지 않는 것은 판단 기준이 이 흐름 밖에 있기 때문이다 — 같은 이미지가 타임라인에도
     * 붙어 있으면 살려 둬야 하고, 실제 파일 삭제는 커밋된 뒤 워커가 한다.
     *
     * <p>주인 인자로 이전 자산의 업로더를 그대로 넘긴다. 피드 낙서는 올린 사람과 문 주인이 다르고 교체할
     * 때마다 바뀌어, 「지금 요청한 사람」을 넘기면 남이 올린 이전 낙서가 영영 회수되지 않는다. 시드가 넣은
     * 공용 자산은 업로더가 없어 {@code isUploadedBy(null)} 이 false 라 그대로 걸러진다.
     */
    private void release(final Asset previous) {
        if (Objects.isNull(previous)) {
            return;
        }
        releaseAssetService.execute(previous, previous.getUploaderId());
    }
}
