package umonaz.omnibus.event;

/**
 * 시스템 푸시의 종류. 사용자 알림 설정 한 칸과 짝을 이룬다.
 *
 * <p>앱은 payload 의 {@code type} 으로 이 이름을 그대로 받아 화면을 고른다. 이름을 바꾸면 이미 배포된 앱이 알림을 눌러도
 * 갈 곳을 모르게 되므로, 새 종류는 더하기만 한다.
 *
 * <p>한 종류가 알림 설정 한 칸과 짝을 이루므로, 끌 칸이 없는 알림은 여기 두지 않는다. 노크 2종은 설정에 knockReceived ·
 * knockVisitGranted 가 생기면서 더해졌다.
 */
public enum PushCategory {

    /** 다른 사용자가 내 문에 포스트잇을 붙였다. 설정: {@code newPostit} */
    NEW_POSTIT,

    /** 다른 사용자가 내 문에 낙서를 남겼다. 설정: {@code newDoodle} */
    NEW_DOODLE,

    /** 인연 요청을 받았다. 설정: {@code inyeonRequest} */
    INYEON_REQUEST,

    /** 내가 보낸 인연 요청이 수락되었다. 설정: {@code inyeonAcceptance} */
    INYEON_ACCEPTANCE,

    /** 내 문에 붙어 있던 전단지가 지워졌다. 설정: {@code flyerDeleted} */
    FLYER_DELETED,

    /** 다른 사용자가 내 문에 노크했다. 설정: {@code knockReceived} */
    KNOCK_RECEIVED,

    /** 내가 보낸 노크에 문 주인이 방문을 허가했다. 설정: {@code knockVisitGranted} */
    KNOCK_VISIT_GRANTED,

    /** 운영자가 소식을 게시했다. 설정: {@code eventNoti} */
    NEWS
}
