package umonaz.omnibus.ad.facade;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import umonaz.omnibus.ad.domain.command.DoorAdDeleteCommand;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.port.in.DeleteDoorAdService;
import umonaz.omnibus.ad.port.in.GetDoorAdService;

@Component
@RequiredArgsConstructor
public class DoorAdFacade {

    private final GetDoorAdService getDoorAdService;
    private final DeleteDoorAdService deleteDoorAdService;

    public List<DoorAd> findActiveAds(final UUID doorId) {
        return getDoorAdService.findActiveByDoorId(doorId);
    }

    public DoorAd deleteAd(final UUID doorAdId, final UUID loginUserId, final DoorAdDeleteCommand command) {
        return deleteDoorAdService.delete(doorAdId, loginUserId, command);
    }
}
