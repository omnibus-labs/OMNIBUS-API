package umonaz.omnibus.ad.policy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.ad.domain.model.entity.AdCampaign;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.ad.exception.NoSelectableAdImageException;

@DisplayName("AdImageSelector — 붙일 전단지 이미지 뽑기")
class AdImageSelectorTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 8, 30, 12, 0);
    private static final int DRAWS = 4000;

    private final AdImageSelector selector = new AdImageSelector();

    @Test
    @DisplayName("가중치가 같으면 균등하다 — 1차 테스트 이미지 2종이 이 경우다")
    void select_같은가중치_균등() {
        AdImage first = adImage(1, true, null);
        AdImage second = adImage(1, true, null);

        Map<UUID, Integer> counts = draw(List.of(first, second));

        assertThat(counts.get(first.getId())).isBetween(DRAWS / 3, DRAWS * 2 / 3);
        assertThat(counts.get(second.getId())).isBetween(DRAWS / 3, DRAWS * 2 / 3);
    }

    @Test
    @DisplayName("가중치가 크면 더 자주 뽑힌다 — 유료 광고가 들어와도 뽑는 코드는 그대로다")
    void select_가중치_비례() {
        AdImage heavy = adImage(9, true, null);
        AdImage light = adImage(1, true, null);

        Map<UUID, Integer> counts = draw(List.of(heavy, light));

        assertThat(counts.getOrDefault(heavy.getId(), 0)).isGreaterThan(counts.getOrDefault(light.getId(), 0));
    }

    @Test
    @DisplayName("내려진 이미지와 게재 기간 밖 캠페인은 후보에서 빠진다")
    void select_선택불가한_후보_제외() {
        AdImage active = adImage(1, true, null);
        AdImage inactive = adImage(1, false, null);
        AdImage expired = adImage(1, true, campaign(NOW.minusDays(10), NOW.minusDays(1)));

        Map<UUID, Integer> counts = draw(List.of(active, inactive, expired));

        assertThat(counts).containsOnlyKeys(active.getId());
    }

    @Test
    @DisplayName("가중치 0 은 뽑히지 않는다 — 노출을 멈추는 또 하나의 손잡이다")
    void select_가중치0_제외() {
        AdImage zero = adImage(0, true, null);
        AdImage normal = adImage(1, true, null);

        assertThat(draw(List.of(zero, normal))).containsOnlyKeys(normal.getId());
    }

    @Test
    @DisplayName("뽑을 수 있는 이미지가 하나도 없으면 AD-003 이다 — 배치가 이 회차를 건너뛴다")
    void select_후보없음_예외() {
        assertThatThrownBy(() -> selector.select(List.of(adImage(1, false, null)), NOW))
                .isInstanceOf(NoSelectableAdImageException.class);

        assertThatThrownBy(() -> selector.select(List.of(), NOW)).isInstanceOf(NoSelectableAdImageException.class);
    }

    private Map<UUID, Integer> draw(final List<AdImage> candidates) {
        Map<UUID, Integer> counts = new HashMap<>();
        for (int index = 0; index < DRAWS; index++) {
            counts.merge(selector.select(candidates, NOW).getId(), 1, Integer::sum);
        }
        return counts;
    }

    private static AdImage adImage(final int weight, final boolean active, final AdCampaign campaign) {
        return AdImage.builder()
                .id(UUID.randomUUID())
                .weight(weight)
                .active(active)
                .campaign(campaign)
                .build();
    }

    private static AdCampaign campaign(final LocalDateTime activeFrom, final LocalDateTime activeTo) {
        return AdCampaign.builder()
                .id(UUID.randomUUID())
                .name("캠페인")
                .weight(1)
                .activeFrom(activeFrom)
                .activeTo(activeTo)
                .build();
    }
}
