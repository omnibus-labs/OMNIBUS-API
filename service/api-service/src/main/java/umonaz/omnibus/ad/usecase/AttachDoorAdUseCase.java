package umonaz.omnibus.ad.usecase;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.projection.DoorAdAttachTarget;
import umonaz.omnibus.ad.policy.AdImageSelector;
import umonaz.omnibus.ad.policy.DoorAdPlacementPolicy;
import umonaz.omnibus.ad.port.in.AttachDoorAdService;
import umonaz.omnibus.ad.port.out.AdImageLoader;
import umonaz.omnibus.ad.port.out.DoorAdLoader;
import umonaz.omnibus.ad.port.out.DoorAdSaver;
import umonaz.omnibus.door.domain.projection.DoorPosition;
import umonaz.omnibus.postit.port.out.PostItLoader;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

/**
 * 미접속 문에 밀린 전단지를 붙인다.
 *
 * <p>붙일 장수는 「마지막 접속과 마지막 부착 중 나중 시각」에서 지금까지 12시간이 몇 번 지났는지로 정한다.
 * 실행 주기가 아니라 경과 시간이 기준이라, 서버가 몇 시간 멈춰 있다 올라와도 그 사이 몫이 다음 실행에서 함께
 * 붙는다. 반대로 배치를 자주 돌려도 12시간이 지나지 않았으면 아무것도 붙지 않는다.
 *
 * <p>문당 상한 15장은 여기서 다시 확인한다. 조회 시점과 저장 시점 사이에 삭제·부착이 끼어들 수 있지만,
 * 한 실행이 상한을 넘겨 붙이지 않도록 막는 것으로 충분하다. 잠깐 어긋나도 다음 실행이 현재 값을 다시 읽는다.
 */
@Slf4j
@UseCase
public class AttachDoorAdUseCase implements AttachDoorAdService {

    private final DoorAdLoader doorAdLoader;
    private final DoorAdSaver doorAdSaver;
    private final AdImageLoader adImageLoader;
    private final PostItLoader postItLoader;
    private final UserLoader userLoader;
    private final AdImageSelector adImageSelector;
    private final DoorAdPlacementPolicy placementPolicy;
    private final Duration idlePeriod;
    private final int batchSize;

    public AttachDoorAdUseCase(
            final DoorAdLoader doorAdLoader,
            final DoorAdSaver doorAdSaver,
            final AdImageLoader adImageLoader,
            final PostItLoader postItLoader,
            final UserLoader userLoader,
            final AdImageSelector adImageSelector,
            final DoorAdPlacementPolicy placementPolicy,
            @Value("${omnibus.ad.idle-period-hours:12}") final long idlePeriodHours,
            @Value("${omnibus.ad.attach-batch-size:500}") final int batchSize) {
        this.doorAdLoader = doorAdLoader;
        this.doorAdSaver = doorAdSaver;
        this.adImageLoader = adImageLoader;
        this.postItLoader = postItLoader;
        this.userLoader = userLoader;
        this.adImageSelector = adImageSelector;
        this.placementPolicy = placementPolicy;
        this.idlePeriod = Duration.ofHours(idlePeriodHours);
        this.batchSize = batchSize;
    }

    @Override
    @Transactional
    public int attachToIdleDoors() {
        LocalDateTime now = LocalDateTime.now();

        List<DoorAdAttachTarget> targets =
                doorAdLoader.loadAttachTargets(now.minus(idlePeriod), DoorAd.MAX_ACTIVE_PER_DOOR, batchSize);

        if (targets.isEmpty()) {
            return 0;
        }

        List<AdImage> adImages = adImageLoader.loadActive();
        if (adImages.isEmpty()) {
            // 시드가 아직 돌지 않았거나 운영자가 이미지를 전부 내린 상태다. 다음 실행에서 다시 본다.
            log.warn("[AttachDoorAd] 부착할 전단지 이미지가 없어 건너뛴다 targets={}", targets.size());
            return 0;
        }

        List<UUID> doorIds = targets.stream().map(DoorAdAttachTarget::doorId).toList();

        Map<UUID, List<DoorPosition>> attachedFlyers = groupByDoor(doorAdLoader.loadActivePositionsByDoorIds(doorIds));
        Map<UUID, List<DoorPosition>> attachedPostits = groupByDoor(postItLoader.loadPositionsByDoorIds(doorIds));
        Map<UUID, Users> owners = loadOwners(targets);

        List<DoorAd> newDoorAds = new ArrayList<>();
        for (DoorAdAttachTarget target : targets) {
            newDoorAds.addAll(buildDoorAds(target, owners, attachedFlyers, attachedPostits, adImages, now));
        }

        if (newDoorAds.isEmpty()) {
            return 0;
        }

        doorAdSaver.executeAll(newDoorAds);
        return newDoorAds.size();
    }

    /**
     * 한 문에 이번 실행에서 붙일 전단지들을 만든다.
     *
     * <p>부착 시각은 실행 시각이 아니라 12시간 경계로 찍는다. 실행 시각으로 몰아 찍으면 다음 실행의 기준점이
     * 배치가 도는 시각에 끌려가, 배치를 늦게 돌린 만큼 12시간 격자가 통째로 밀린다.
     */
    private List<DoorAd> buildDoorAds(
            final DoorAdAttachTarget target,
            final Map<UUID, Users> owners,
            final Map<UUID, List<DoorPosition>> attachedFlyers,
            final Map<UUID, List<DoorPosition>> attachedPostits,
            final List<AdImage> adImages,
            final LocalDateTime now) {

        Users owner = owners.get(target.doorOwnerUserId());
        if (Objects.isNull(owner) || Objects.isNull(owner.getDoor())) {
            return Collections.emptyList();
        }

        LocalDateTime base = target.countingBaseAt();
        long elapsedPeriods = Duration.between(base, now).toMillis() / idlePeriod.toMillis();
        long room = DoorAd.MAX_ACTIVE_PER_DOOR - target.activeCount();
        long attachCount = Math.min(elapsedPeriods, room);

        if (attachCount <= 0) {
            return Collections.emptyList();
        }

        List<DoorPosition> occupiedFlyers = attachedFlyers.getOrDefault(target.doorId(), Collections.emptyList());
        List<DoorPosition> occupiedPostits = attachedPostits.getOrDefault(target.doorId(), Collections.emptyList());

        List<DoorAd> doorAds = new ArrayList<>();
        for (long index = 0; index < attachCount; index++) {
            var position = placementPolicy.nextPosition(occupiedFlyers, occupiedPostits);
            occupiedFlyers = placementPolicy.plus(occupiedFlyers, target.doorId(), position);

            doorAds.add(DoorAd.builder()
                    .door(owner.getDoor())
                    .doorOwner(owner)
                    .adImage(adImageSelector.select(adImages, now))
                    .position(position)
                    .attachedAt(base.plus(idlePeriod.multipliedBy(index + 1)))
                    .build());
        }
        return doorAds;
    }

    private Map<UUID, Users> loadOwners(final List<DoorAdAttachTarget> targets) {
        List<UUID> ownerIds =
                targets.stream().map(DoorAdAttachTarget::doorOwnerUserId).toList();
        return userLoader.loadByIds(ownerIds).stream().collect(Collectors.toMap(Users::getId, Function.identity()));
    }

    private Map<UUID, List<DoorPosition>> groupByDoor(final List<DoorPosition> positions) {
        return positions.stream().collect(Collectors.groupingBy(DoorPosition::doorId));
    }
}
