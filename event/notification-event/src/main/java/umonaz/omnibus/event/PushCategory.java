package umonaz.omnibus.event;

/**
 * 시스템 푸시의 종류. 사용자 알림 설정 한 칸과 짝을 이룬다.
 *
 * <p>앱은 payload 의 {@code type} 으로 이 이름을 그대로 받아 화면을 고른다. 이름을 바꾸면 이미 배포된 앱이 알림을 눌러도
 * 갈 곳을 모르게 되므로, 새 종류는 더하기만 한다.
 *
 * <p>노크는 없다. 알림 설정 8종에 노크 칸이 없어 끌 수 없는 푸시가 되기 때문이다. 토글이 생길 때 더한다.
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

    /** 운영자가 소식을 게시했다. 설정: {@code eventNoti} */
    NEWS
}
