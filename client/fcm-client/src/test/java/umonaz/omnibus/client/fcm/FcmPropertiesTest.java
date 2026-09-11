package umonaz.omnibus.client.fcm;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("FcmProperties")
class FcmPropertiesTest {

    @Test
    @DisplayName("문자열로 찍혀도 자격증명은 나가지 않는다 — 설정 바인딩 오류·디버그 로그가 레코드를 통째로 찍는다")
    void 자격증명_가림() {
        FcmProperties properties = new FcmProperties("c2VjcmV0LXNlcnZpY2UtYWNjb3VudA==", null, null, null);

        assertThat(properties.toString()).doesNotContain("c2VjcmV0").contains("credentials=***");
    }

    @Test
    @DisplayName("주소와 타임아웃은 기본값으로 돈다 — application.yml 에는 자격증명만 넣으면 된다")
    void 기본값() {
        FcmProperties properties = new FcmProperties(null, null, null, null);

        assertThat(properties.baseUrl()).isEqualTo("https://fcm.googleapis.com");
        assertThat(properties.connectTimeout()).isEqualTo(Duration.ofSeconds(2));
        assertThat(properties.readTimeout()).isEqualTo(Duration.ofSeconds(5));
        assertThat(properties.toString()).contains("credentials=<none>");
    }
}
