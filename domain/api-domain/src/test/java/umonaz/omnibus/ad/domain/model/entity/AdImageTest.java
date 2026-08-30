package umonaz.omnibus.ad.domain.model.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;

@DisplayName("AdImage — 전단지 이미지 카탈로그")
class AdImageTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 8, 30, 12, 0);

    @Nested
    @DisplayName("isSelectableAt — 지금 붙일 수 있는 이미지인지")
    class IsSelectableAt {

        @Test
        @DisplayName("캠페인 없는 운영자 이미지는 기간 제한을 받지 않는다")
        void 캠페인없음_항상선택가능() {
            assertThat(adImage(null, true).isSelectableAt(NOW)).isTrue();
        }

        @Test
        @DisplayName("내려진 이미지는 캠페인과 무관하게 뽑히지 않는다")
        void 비활성_선택불가() {
            assertThat(adImage(null, false).isSelectableAt(NOW)).isFalse();
        }

        @Test
        @DisplayName("캠페인 게재 기간 안이면 뽑힌다")
        void 캠페인_기간내_선택가능() {
            AdCampaign campaign = campaign(1, NOW.minusDays(1), NOW.plusDays(1));

            assertThat(adImage(campaign, true).isSelectableAt(NOW)).isTrue();
        }

        @Test
        @DisplayName("캠페인 게재 기간 밖이면 뽑히지 않는다")
        void 캠페인_기간외_선택불가() {
            assertThat(adImage(campaign(1, NOW.plusDays(1), null), true).isSelectableAt(NOW))
                    .isFalse();
            assertThat(adImage(campaign(1, null, NOW), true).isSelectableAt(NOW))
                    .isFalse();
        }

        @Test
        @DisplayName("기간이 비어 있는 쪽은 제한 없음으로 본다")
        void 캠페인_기간_비어있음_제한없음() {
            assertThat(adImage(campaign(1, null, null), true).isSelectableAt(NOW))
                    .isTrue();
        }
    }

    @Nested
    @DisplayName("selectionWeight — 뽑기 가중치")
    class SelectionWeight {

        @Test
        @DisplayName("캠페인이 없으면 이미지 가중치가 그대로 쓰인다")
        void 캠페인없음_이미지가중치() {
            assertThat(adImage(null, true).toBuilder().weight(3).build().selectionWeight())
                    .isEqualTo(3);
        }

        @Test
        @DisplayName("캠페인이 있으면 캠페인 가중치와 곱한다 — 유료 광고를 더 자주 노출하는 자리다")
        void 캠페인있음_곱셈() {
            AdImage adImage =
                    adImage(campaign(4, null, null), true).toBuilder().weight(3).build();

            assertThat(adImage.selectionWeight()).isEqualTo(12);
        }

        @Test
        @DisplayName("1차처럼 값이 모두 1 이면 균등하다")
        void 기본값_균등() {
            assertThat(adImage(null, true).selectionWeight()).isEqualTo(1);
        }
    }

    @Test
    @DisplayName("imageUrl 은 asset 의 URL 을 그대로 쓴다 — 카탈로그에 URL 을 복제하지 않는다")
    void imageUrl_asset_위임() {
        Asset asset = Asset.builder()
                .id(UUID.randomUUID())
                .fullURI("http://localhost/api/asset/abc")
                .build();

        AdImage adImage = adImage(null, true).toBuilder().image(asset).build();

        assertThat(adImage.imageUrl()).isEqualTo("http://localhost/api/asset/abc");
    }

    private static AdImage adImage(final AdCampaign campaign, final boolean active) {
        return AdImage.builder()
                .id(UUID.randomUUID())
                .campaign(campaign)
                .active(active)
                .build();
    }

    private static AdCampaign campaign(final int weight, final LocalDateTime activeFrom, final LocalDateTime activeTo) {
        return AdCampaign.builder()
                .id(UUID.randomUUID())
                .name("캠페인")
                .weight(weight)
                .activeFrom(activeFrom)
                .activeTo(activeTo)
                .build();
    }
}
