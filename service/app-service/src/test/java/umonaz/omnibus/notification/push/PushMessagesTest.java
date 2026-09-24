package umonaz.omnibus.notification.push;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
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
        FcmMessage message = PushMessages.of(category, targetId, null, "지연");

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

        FcmMessage message = PushMessages.of(PushCategory.NEW_POSTIT, targetId, notificationId, null);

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

    @Test
    @DisplayName("인연 요청·수락은 상대 이름을 본문에 싣는다 — 잠금화면에서 누구인지가 곧 알림의 값이다")
    void 인연_이름() {
        assertThat(PushMessages.of(PushCategory.INYEON_REQUEST, targetId, null, "지연")
                        .body())
                .isEqualTo("지연님이 인연을 신청했어요");
        assertThat(PushMessages.of(PushCategory.INYEON_ACCEPTANCE, targetId, null, "민수")
                        .body())
                .isEqualTo("민수님과의 인연이 맺어졌어요");
    }

    @Test
    @DisplayName("노크는 받은 쪽은 이름 없이, 허가받은 쪽은 문 주인 이름을 싣고 노크 세그먼트로 잇는다")
    void 노크() {
        FcmMessage received = PushMessages.of(PushCategory.KNOCK_RECEIVED, targetId, targetId, "민수");
        FcmMessage granted = PushMessages.of(PushCategory.KNOCK_VISIT_GRANTED, targetId, targetId, "민수");

        assertThat(received.body()).isEqualTo("누군가 내 문을 두드렸어요");
        assertThat(granted.body()).isEqualTo("민수님에게 방문 허가를 받았어요");
        assertThat(received.data()).containsEntry("link", "/notifications/knock-activities");
        assertThat(granted.data()).containsEntry("link", "/notifications/knock-activities");
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(
            value = PushCategory.class,
            names = {"INYEON_REQUEST", "INYEON_ACCEPTANCE", "KNOCK_VISIT_GRANTED"},
            mode = EnumSource.Mode.EXCLUDE)
    @DisplayName("그 밖의 종류는 이름을 넘겨도 본문에 섞이지 않는다 — 문에 남긴 것은 잠금화면에 싣지 않는다")
    void 이름_미포함(final PushCategory category) {
        assertThat(PushMessages.needsActorName(category)).isFalse();
        assertThat(PushMessages.of(category, targetId, null, "지연").body()).doesNotContain("지연");
    }

    @ParameterizedTest(name = "이름이 [{0}] 이면 상대")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    @DisplayName("이름을 알 수 없으면 「상대」로 대체한다 — 발송 직전에 탈퇴했거나 이름이 비어 있는 경우")
    void 이름_없음(final String actorName) {
        assertThat(PushMessages.of(PushCategory.INYEON_REQUEST, targetId, null, actorName)
                        .body())
                .isEqualTo("상대님이 인연을 신청했어요");
    }

    @Test
    @DisplayName("이름이 길면 잘라서 싣는다 — 잠금화면 한두 줄에 문구가 남아야 한다")
    void 이름_길이() {
        assertThat(PushMessages.of(PushCategory.INYEON_REQUEST, targetId, null, "가나다라마바사아자차카타")
                        .body())
                .isEqualTo("가나다라마바사아자차…님이 인연을 신청했어요");
    }
}
