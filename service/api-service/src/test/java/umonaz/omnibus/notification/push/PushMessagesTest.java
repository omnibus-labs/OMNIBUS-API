package umonaz.omnibus.notification.push;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import umonaz.omnibus.client.fcm.FcmMessage;
import umonaz.omnibus.event.PushCategory;

/**
 * 앱과의 계약인 payload 모양을 고정한다. 여기 적힌 키와 링크를 앱이 그대로 읽는다(docs/FCM_PUSH_SPEC.md).
 */
@DisplayName("PushMessages — payload·딥링크")
class PushMessagesTest {

    private final UUID targetId = UUID.randomUUID();

    @ParameterizedTest(name = "{0}")
    @EnumSource(PushCategory.class)
    @DisplayName("모든 종류가 제목·본문과 앱 내부 경로를 갖는다 — 종류를 더하고 문구를 빠뜨리면 여기서 걸린다")
    void 모든_종류(final PushCategory category) {
        FcmMessage message = PushMessages.of(category, targetId, null);

        assertThat(message.title()).isNotBlank();
        assertThat(message.body()).isNotBlank();
        assertThat(message.data())
                .containsEntry("type", category.name())
                .containsEntry("targetId", targetId.toString())
                .doesNotContainKey("notificationId");
        assertThat(message.data().get("link")).startsWith("/").doesNotContain("://");
    }

    @Test
    @DisplayName("알림함 레코드가 있으면 그 id 를 함께 싣는다 — 탭한 알림을 알림함에서 찾을 수 있게")
    void 알림함_id() {
        UUID notificationId = UUID.randomUUID();

        FcmMessage message = PushMessages.of(PushCategory.NEW_POSTIT, targetId, notificationId);

        assertThat(message.data())
                .containsEntry("notificationId", notificationId.toString())
                .containsEntry("link", "/notifications/door-activities");
    }

    @Test
    @DisplayName("소식은 제목을 본문으로 싣고 상세 화면으로 잇는다 — 웹뷰 주소는 싣지 않는다")
    void 소식() {
        FcmMessage message = PushMessages.news(targetId, "추석 연휴 고객센터 운영 안내");

        assertThat(message.body()).isEqualTo("추석 연휴 고객센터 운영 안내");
        assertThat(message.data())
                .containsEntry("type", "NEWS")
                .containsEntry("targetId", targetId.toString())
                .containsEntry("link", "/notifications/news/" + targetId);
    }
}
