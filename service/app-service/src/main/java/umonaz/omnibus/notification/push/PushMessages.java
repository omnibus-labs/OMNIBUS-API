package umonaz.omnibus.notification.push;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.client.fcm.FcmMessage;
import umonaz.omnibus.event.PushCategory;

public final class PushMessages {

    private static final String DOOR_ACTIVITIES_LINK = "/notifications/door-activities";

    private static final String NEWS_LINK_PREFIX = "/notifications/news/";

    private static final String KNOCK_ACTIVITIES_LINK = "/notifications/knock-activities";

    private static final int MAX_ACTOR_NAME_LENGTH = 10;

    private static final String UNKNOWN_ACTOR = "상대";

    private PushMessages() {}

    public static boolean needsActorName(final PushCategory category) {
        return switch (category) {
            case INYEON_REQUEST, INYEON_ACCEPTANCE, KNOCK_VISIT_GRANTED -> true;
            case NEW_POSTIT, NEW_DOODLE, FLYER_DELETED, KNOCK_RECEIVED, NEWS -> false;
        };
    }

    public static FcmMessage of(
            final PushCategory category, final UUID targetId, final UUID notificationId, final String actorName) {
        final String actor = displayName(actorName);
        return switch (category) {
            case NEW_POSTIT ->
                message(category, "새 포스트잇", "누군가 내 문에 포스트잇을 붙였어요", DOOR_ACTIVITIES_LINK, targetId, notificationId);
            case NEW_DOODLE ->
                message(category, "새 낙서", "누군가 내 문에 낙서를 남겼어요", DOOR_ACTIVITIES_LINK, targetId, notificationId);
            case INYEON_REQUEST ->
                message(category, "인연 요청", actor + "님이 인연을 신청했어요", "/relations/received", targetId, notificationId);
            case INYEON_ACCEPTANCE ->
                message(category, "인연 수락", actor + "님과의 인연이 맺어졌어요", "/relations", targetId, notificationId);
            case FLYER_DELETED ->
                message(category, "전단지 사라짐", "내 문에 붙어 있던 전단지가 사라졌어요", "/mydoor", targetId, notificationId);
            case KNOCK_RECEIVED ->
                message(category, "새 노크", "누군가 내 문을 두드렸어요", KNOCK_ACTIVITIES_LINK, targetId, notificationId);
            case KNOCK_VISIT_GRANTED ->
                message(category, "방문 허가", actor + "님에게 방문 허가를 받았어요", KNOCK_ACTIVITIES_LINK, targetId, notificationId);
            case NEWS ->
                message(category, "새 소식", "새로운 소식이 올라왔어요", NEWS_LINK_PREFIX + targetId, targetId, notificationId);
        };
    }

    public static FcmMessage news(final UUID newsId, final String title) {
        return message(PushCategory.NEWS, "새 소식", title, NEWS_LINK_PREFIX + newsId, newsId, null);
    }

    private static String displayName(final String actorName) {
        if (Objects.isNull(actorName) || actorName.isBlank()) {
            return UNKNOWN_ACTOR;
        }
        final String trimmed = actorName.strip();
        if (trimmed.length() <= MAX_ACTOR_NAME_LENGTH) {
            return trimmed;
        }
        return trimmed.substring(0, MAX_ACTOR_NAME_LENGTH) + "…";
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
