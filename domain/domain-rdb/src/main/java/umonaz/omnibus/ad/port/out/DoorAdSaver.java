package umonaz.omnibus.ad.port.out;

import java.util.List;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;

public interface DoorAdSaver {

    public DoorAd execute(final DoorAd doorAd);

    public List<DoorAd> executeAll(final List<DoorAd> doorAds);
}
