package umonaz.omnibus.ad.port.in;

import java.util.UUID;
import umonaz.omnibus.ad.domain.model.constant.DeleteSource;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;

public interface DeleteDoorAdService {

    public DoorAd delete(final UUID doorAdId, final UUID loginUserId, final DeleteSource deleteSource);
}
