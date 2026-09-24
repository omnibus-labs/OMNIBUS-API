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
 * <p><b>남긴 내용은 싣지 않는다.</b> 잠금화면은 기기를 든 사람 누구에게나 보이고, 문에 남긴 포스트잇·낙서는 사용자 사이의
 * 사적인 정보다. 문구는 「무슨 일이 있었다」까지만 말하고, 무엇을 남겼는지는 앱을 열어 알림함에서 본다.
 *
 * <p><b>이름은 인연 요청·수락과 방문 허가에만 싣는다.</b> 셋은 상대가 누구인지가 곧 알림의 값이다 — 누가 신청했는지, 누가
 * 문을 열어 주었는지 모르는 알림은 앱을 열기 전까지 아무것도 알려 주지 않는다. 반대로 포스트잇·낙서·전단지·노크 수신은
 * 「내 문에 무슨 일이 있었다」로 충분해, 이름을 실으면 잠금화면에 드러나는 관계만 늘고 알림의 값은 그대로다. 어느 쪽인지는
 * {@link #needsActorName} 한 곳에 있고, 이름을 받지 않는 종류는 문구를 만들 때 값을 쓰지 않아 실수로 실을 수 없다.
 *
 * <p>{@code link} 는 서버가 고정 경로와 id 로만 만든다. 스킴 없는 앱 내부 경로라 앱 딥링크 스킴과 어긋날 일이 없고, 사용자나
 * 운영자가 넣은 값이 섞이지 않아 푸시 한 건으로 임의의 주소를 열게 할 수 없다. 소식의 웹뷰 주소도 싣지 않는다 — 앱이 상세
 * API 로 받아 여는데, 그 값은 저장할 때 이미 http·https 로 검증되었다.
 */
public final class PushMessages {

    private static final String DOOR_ACTIVITIES_LINK = "/notifications/door-activities";

    private static final String NEWS_LINK_PREFIX = "/notifications/news/";

    private static final String KNOCK_ACTIVITIES_LINK = "/notifications/knock-activities";

    /**
     * 잠금화면에 실을 이름의 길이 상한. 넘으면 말줄임표로 자른다.
     *
     * <p>이름은 본인인증(NICE)에서 온 값이라 실제로는 이 길이를 넘지 않는다. 그래도 자르는 것은 문구가 이름 한 칸 때문에
     * 잘려 「…님이」로 끝나지 않게 하기 위해서고, 이름이 사용자 입력이 되는 날 이 파일을 고치지 않아도 되기 때문이다.
     */
    private static final int MAX_ACTOR_NAME_LENGTH = 10;

    /** 이름을 알 수 없을 때 쓰는 말. 발송 직전에 탈퇴했거나 이름이 비어 있는 사용자다. */
    private static final String UNKNOWN_ACTOR = "상대";

    private PushMessages() {}

    /**
     * 이 종류의 문구가 알림을 일으킨 사람의 이름을 쓰는가.
     *
     * <p>보내는 쪽({@code PushDispatcher})이 이름을 읽을지 정할 때 쓴다. 쓰지 않는 종류까지 이름을 읽으면 발송마다 조회가
     * 한 번씩 늘고, 실을 일 없는 개인정보가 발송 경로를 돌아다닌다.
     */
    public static boolean needsActorName(final PushCategory category) {
        return switch (category) {
            case INYEON_REQUEST, INYEON_ACCEPTANCE, KNOCK_VISIT_GRANTED -> true;
            case NEW_POSTIT, NEW_DOODLE, FLYER_DELETED, KNOCK_RECEIVED, NEWS -> false;
        };
    }

    /**
     * 한 건의 푸시 문구와 {@code data} 를 만든다.
     *
     * @param actorName 알림을 일으킨 사람의 이름. {@link #needsActorName} 이 거짓인 종류는 쓰지 않으므로 {@code null} 이어도 된다
     */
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

    /** 소식 푸시. 운영자가 쓴 제목을 본문으로 싣는다 — 공지라 사적인 정보가 아니고, 무엇에 대한 소식인지가 곧 알림의 가치다. */
    public static FcmMessage news(final UUID newsId, final String title) {
        return message(PushCategory.NEWS, "새 소식", title, NEWS_LINK_PREFIX + newsId, newsId, null);
    }

    /** 문구에 넣을 이름. 비어 있으면 「상대」로, 길면 잘라서 쓴다. 문구가 이름 때문에 무너지지 않게 하는 것이 전부다. */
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
