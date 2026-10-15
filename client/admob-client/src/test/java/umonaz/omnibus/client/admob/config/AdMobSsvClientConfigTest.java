package umonaz.omnibus.client.admob.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import umonaz.omnibus.client.admob.AdMobSsvProperties;

@ExtendWith(OutputCaptureExtension.class)
@DisplayName("AdMobSsvClientConfig — 허용 ad unit 기동 경고")
class AdMobSsvClientConfigTest {

    private static final String WARNING = "allowed-ad-units 가 비어 있어";

    @Test
    @DisplayName("허용 목록이 비어 있으면 기동 시 WARN 을 남긴다 — 운영자가 열린 채인 것을 알아차리는 유일한 신호다")
    void warnsWhenAllowlistIsEmpty(final CapturedOutput output) {
        new AdMobSsvClientConfig(new AdMobSsvProperties(null, null, null, null, null, null));

        assertThat(output).contains(WARNING);
    }

    @Test
    @DisplayName("허용 목록이 있으면 경고하지 않는다")
    void silentWhenAllowlistIsSet(final CapturedOutput output) {
        new AdMobSsvClientConfig(new AdMobSsvProperties(null, null, null, null, null, List.of("1234567890")));

        assertThat(output).doesNotContain(WARNING);
    }
}
