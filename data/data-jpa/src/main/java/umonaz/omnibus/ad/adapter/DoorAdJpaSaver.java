package umonaz.omnibus.ad.adapter;

import java.util.List;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.port.out.DoorAdSaver;
import umonaz.omnibus.ad.repository.DoorAdRepository;
import umonaz.omnibus.data.annotation.Saver;

@Saver
@RequiredArgsConstructor
public class DoorAdJpaSaver implements DoorAdSaver {

    private final DoorAdRepository doorAdRepository;

    @Override
    public DoorAd execute(final DoorAd doorAd) {
        return doorAdRepository.save(doorAd);
    }

    @Override
    public List<DoorAd> executeAll(final List<DoorAd> doorAds) {
        return doorAdRepository.saveAll(doorAds);
    }
}
