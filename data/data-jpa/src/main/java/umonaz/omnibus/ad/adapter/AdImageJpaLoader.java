package umonaz.omnibus.ad.adapter;

import java.util.List;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.port.out.AdImageLoader;
import umonaz.omnibus.ad.repository.AdImageRepository;
import umonaz.omnibus.data.annotation.Loader;

@Loader
@RequiredArgsConstructor
public class AdImageJpaLoader implements AdImageLoader {

    private final AdImageRepository adImageRepository;

    @Override
    public List<AdImage> loadActive() {
        return adImageRepository.findAllActive();
    }
}
