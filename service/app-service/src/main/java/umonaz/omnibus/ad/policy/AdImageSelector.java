package umonaz.omnibus.ad.policy;

import java.time.LocalDateTime;
import java.util.List;
import java.util.random.RandomGenerator;
import org.springframework.stereotype.Component;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.exception.NoSelectableAdImageException;

@Component
public class AdImageSelector {

    private final RandomGenerator random = RandomGenerator.getDefault();

    public AdImage select(final List<AdImage> candidates, final LocalDateTime at) {
        List<AdImage> selectable = candidates.stream()
                .filter(adImage -> adImage.isSelectableAt(at))
                .filter(adImage -> adImage.selectionWeight() > 0)
                .toList();

        if (selectable.isEmpty()) {
            throw new NoSelectableAdImageException();
        }

        int totalWeight = selectable.stream().mapToInt(AdImage::selectionWeight).sum();
        int pick = random.nextInt(totalWeight);

        for (AdImage adImage : selectable) {
            pick -= adImage.selectionWeight();
            if (pick < 0) {
                return adImage;
            }
        }
        return selectable.get(selectable.size() - 1);
    }
}
