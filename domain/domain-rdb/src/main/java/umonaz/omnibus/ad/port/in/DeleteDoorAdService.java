package umonaz.omnibus.ad.port.in;

import java.util.UUID;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;

public interface DeleteDoorAdService {

    public DoorAd delete(final UUID doorAdId, final UUID loginUserId, final DoorAdDeleteCommand command);
}
