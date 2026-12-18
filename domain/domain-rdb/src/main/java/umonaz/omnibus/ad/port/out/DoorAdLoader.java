package umonaz.omnibus.ad.port.out;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.projection.DoorAdAttachTarget;
import umonaz.omnibus.door.domain.projection.DoorPosition;

public interface DoorAdLoader {

    public DoorAd loadById(final UUID doorAdId);

    public List<DoorAd> loadActiveByDoorId(final UUID doorId);

    public List<DoorAdAttachTarget> loadAttachTargets(
            final LocalDateTime idleThreshold, final int maxActivePerDoor, final int limit);

    public List<DoorPosition> loadActivePositionsByDoorIds(final List<UUID> doorIds);
}
