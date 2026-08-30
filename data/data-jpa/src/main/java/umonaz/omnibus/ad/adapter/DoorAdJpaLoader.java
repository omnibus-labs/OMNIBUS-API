package umonaz.omnibus.ad.adapter;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.projection.DoorAdAttachTarget;
import umonaz.omnibus.ad.exception.DoorAdNotFoundException;
import umonaz.omnibus.ad.port.out.DoorAdLoader;
import umonaz.omnibus.ad.repository.DoorAdRepository;
import umonaz.omnibus.data.annotation.Loader;
import umonaz.omnibus.door.domain.projection.DoorPosition;

@Loader
@RequiredArgsConstructor
public class DoorAdJpaLoader implements DoorAdLoader {

    private final DoorAdRepository doorAdRepository;

    @Override
    public DoorAd loadById(final UUID doorAdId) {
        return doorAdRepository.findWithDetailsById(doorAdId).orElseThrow(DoorAdNotFoundException::new);
    }

    @Override
    public List<DoorAd> loadActiveByDoorId(final UUID doorId) {
        return doorAdRepository.findActiveByDoorId(doorId);
    }

    @Override
    public List<DoorAdAttachTarget> loadAttachTargets(
            final LocalDateTime idleThreshold, final int maxActivePerDoor, final int limit) {
        return doorAdRepository.findAttachTargets(idleThreshold, maxActivePerDoor, PageRequest.of(0, limit));
    }

    @Override
    public List<DoorPosition> loadActivePositionsByDoorIds(final List<UUID> doorIds) {
        if (doorIds.isEmpty()) {
            return Collections.emptyList();
        }
        return doorAdRepository.findActivePositionsByDoorIds(doorIds);
    }
}
