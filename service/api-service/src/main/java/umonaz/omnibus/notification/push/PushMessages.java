package umonaz.omnibus.notification.push;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.client.fcm.FcmMessage;
import umonaz.omnibus.event.PushCategory;

/**
 * 푸시 종류마다 잠금화면 문구와 앱이 읽을 {@code data} 를 만든다. 앱과의 계약은 {@code docs/FCM_PUSH_SPEC.md} 에 있다.
 *
 * <p><b>누가 무엇을 남겼는지는 싣지 않는다.</b> 잠금화면은 기기를 든 사람 누구에게나 보이고, 문에 남긴 포스트잇·낙서와
 * 인연 관계는 사용자 사이의 사적인 정보다. 문구는 「무슨 일이 있었다」까지만 말하고, 누가 무엇을 남겼는지는 앱을 열어
 * 알림함에서 본다. 메서드가 이름이나 내용을 아예 받지 않아 실수로 실을 수도 없다.
 *
 * <p>{@code link} 는 서버가 고정 경로와 id 로만 만든다. 스킴 없는 앱 내부 경로라 앱 딥링크 스킴과 어긋날 일이 없고, 사용자나
 * 운영자가 넣은 값이 섞이지 않아 푸시 한 건으로 임의의 주소를 열게 할 수 없다. 소식의 웹뷰 주소도 싣지 않는다 — 앱이 상세
 * API 로 받아 여는데, 그 값은 저장할 때 이미 http·https 로 검증되었다.
 */
public final class PushMessages {

    private static final String DOOR_ACTIVITIES_LINK = "/notifications/door-activities";

    private static final String NEWS_LINK_PREFIX = "/notifications/news/";

    private PushMessages() {}

    public static FcmMessage of(final PushCategory category, final UUID targetId, final UUID notificationId) {
        return switch (category) {
            case NEW_POSTIT ->
                message(category, "새 포스트잇", "누군가 내 문에 포스트잇을 붙였어요", DOOR_ACTIVITIES_LINK, targetId, notificationId);
            case NEW_DOODLE ->
                message(category, "새 낙서", "누군가 내 문에 낙서를 남겼어요", DOOR_ACTIVITIES_LINK, targetId, notificationId);
            case INYEON_REQUEST ->
                message(category, "인연 요청", "새 인연 요청이 도착했어요", "/relations/received", targetId, notificationId);
            case INYEON_ACCEPTANCE ->
                message(category, "인연 수락", "보낸 인연 요청이 수락되었어요", "/relations", targetId, notificationId);
            case FLYER_DELETED ->
                message(category, "전단지 사라짐", "내 문에 붙어 있던 전단지가 사라졌어요", "/mydoor", targetId, notificationId);
            case NEWS ->
                message(category, "새 소식", "새로운 소식이 올라왔어요", NEWS_LINK_PREFIX + targetId, targetId, notificationId);
        };
    }

    /** 소식 푸시. 운영자가 쓴 제목을 본문으로 싣는다 — 공지라 사적인 정보가 아니고, 무엇에 대한 소식인지가 곧 알림의 가치다. */
    public static FcmMessage news(final UUID newsId, final String title) {
        return message(PushCategory.NEWS, "새 소식", title, NEWS_LINK_PREFIX + newsId, newsId, null);
    }

    private static FcmMessage message(
            final PushCategory category,
            final String title,
            final String body,
            final String link,
            final UUID targetId,
            final UUID notificationId) {
        final Map<String, String> data = new HashMap<>();
        data.put("type", category.name());
        data.put("link", link);
        if (Objects.nonNull(targetId)) {
            data.put("targetId", targetId.toString());
        }
        if (Objects.nonNull(notificationId)) {
            data.put("notificationId", notificationId.toString());
        }
        return new FcmMessage(title, body, data);
    }
}
