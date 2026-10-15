package umonaz.omnibus.client.admob;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AdMobSsvProperties — 허용 ad unit")
class AdMobSsvPropertiesTest {

    private static AdMobSsvProperties allowing(final List<String> allowedAdUnits) {
        return new AdMobSsvProperties(null, null, null, null, null, allowedAdUnits);
    }

    @Test
    @DisplayName("목록이 비어 있으면 모든 ad unit 을 받는다 — 설정 전 환경이 지금처럼 동작한다")
    void emptyAllowsAll() {
        assertThat(allowing(null).allowsAdUnit("1234567890")).isTrue();
        assertThat(allowing(List.of()).allowsAdUnit(null)).isTrue();
    }

    @Test
    @DisplayName("목록에 없는 ad unit 은 받지 않는다 — 다른 AdMob 앱이 우리 URL 을 등록한 콜백이다")
    void foreignAdUnitIsRejected() {
        assertThat(allowing(List.of("1234567890")).allowsAdUnit("9999999999")).isFalse();
    }

    @Test
    @DisplayName("ad_unit 이 없는 콜백은 목록이 있으면 받지 않는다")
    void missingAdUnitIsRejected() {
        assertThat(allowing(List.of("1234567890")).allowsAdUnit(null)).isFalse();
        assertThat(allowing(List.of("1234567890")).allowsAdUnit(" ")).isFalse();
    }

    @Test
    @DisplayName("콘솔의 전체 ID 와 콜백의 숫자 ID 를 같은 unit 으로 본다 — 운영자가 어느 쪽을 붙여 넣어도 맞는다")
    void fullAndNumericIdsMatch() {
        AdMobSsvProperties properties = allowing(List.of(" ca-app-pub-3940256099942544/1234567890 "));

        assertThat(properties.allowsAdUnit("1234567890")).isTrue();
        assertThat(properties.allowsAdUnit("ca-app-pub-3940256099942544/1234567890"))
                .isTrue();
    }
}
