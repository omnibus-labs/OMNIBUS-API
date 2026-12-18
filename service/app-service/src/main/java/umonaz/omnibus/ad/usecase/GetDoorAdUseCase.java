package umonaz.omnibus.ad.usecase;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.port.in.GetDoorAdService;
import umonaz.omnibus.ad.port.out.DoorAdLoader;
import umonaz.omnibus.service.annotation.UseCase;

@UseCase
@RequiredArgsConstructor
public class GetDoorAdUseCase implements GetDoorAdService {

    private final DoorAdLoader doorAdLoader;

    @Override
    @Transactional(readOnly = true)
    public List<DoorAd> findActiveByDoorId(final UUID doorId) {
        return doorAdLoader.loadActiveByDoorId(doorId);
    }
}
