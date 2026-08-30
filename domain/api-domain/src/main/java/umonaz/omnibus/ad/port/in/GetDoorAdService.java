package umonaz.omnibus.ad.port.in;

import java.util.List;
import java.util.UUID;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;

public interface GetDoorAdService {

    public List<DoorAd> findActiveByDoorId(final UUID doorId);
}
