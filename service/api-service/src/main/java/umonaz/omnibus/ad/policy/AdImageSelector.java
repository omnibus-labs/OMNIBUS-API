package umonaz.omnibus.ad.policy;

import java.time.LocalDateTime;
import java.util.List;
import java.util.random.RandomGenerator;
import org.springframework.stereotype.Component;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.exception.NoSelectableAdImageException;

/**
 * 붙일 전단지 이미지를 하나 고른다.
 *
 * <p>가중치에 비례해 뽑는다. 1차는 운영자 테스트 이미지 2종의 가중치가 모두 1 이고 캠페인이 없어 결과가 균등
 * 무작위와 같다. 유료 광고가 들어오면 {@code weight} 값만 달라지고 이 코드는 그대로다. 「1차는 균등, 나중에
 * 가중치」로 두 벌을 만들면 전환 시점에 뽑기 로직을 새로 검증해야 한다.
 *
 * <p>같은 이미지가 한 문에 여러 장 붙는 것을 막지 않는다. 요청서가 중복 부착을 허용했고, 2종뿐인 카탈로그에서
 * 중복을 막으면 3장째부터 붙일 것이 없어진다.
 */
@Component
public class AdImageSelector {

    private final RandomGenerator random = RandomGenerator.getDefault();

    /**
     * 후보 중 하나를 가중치에 비례해 고른다.
     *
     * @param candidates 카탈로그에서 내려지지 않은 이미지 전체
     * @param at 캠페인 게재 기간을 판정할 기준 시각
     */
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
        // 가중치 합만큼만 뽑았으므로 여기에 닿지 않는다. 방어적으로 마지막 후보를 준다.
        return selectable.get(selectable.size() - 1);
    }
}
