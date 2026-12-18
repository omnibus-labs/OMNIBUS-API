package umonaz.omnibus.ad.port.out;

import java.util.List;
import umonaz.omnibus.ad.domain.model.entity.AdImage;

public interface AdImageLoader {

    public List<AdImage> loadActive();
}
