package umonaz.omnibus.ad.domain.model.constant;

/**
 * 전단지를 지운 화면. 클라이언트가 선택적으로 보낸다.
 *
 * <p>보내지 않으면 비어 있다. 삭제 자체를 막는 값이 아니라, 어느 경로에서 보상형 광고가 더 소비되는지 보려는 기록이다.
 */
public enum DeleteSource {

    /** 내 문에서 지웠다. */
    MY_DOOR,

    /** 피드에서 남의 문을 보다 지웠다. */
    FEED
}
