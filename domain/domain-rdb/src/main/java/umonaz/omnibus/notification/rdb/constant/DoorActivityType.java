package umonaz.omnibus.notification.rdb.constant;

/**
 * 문에서 일어난 활동의 종류. 알림함의 「포스트잇·낙서」 세그먼트를 가른다.
 *
 * <p>{@code relatedEntityId} 가 무엇을 가리키는지도 이 값이 정한다. 종류마다 컬럼을 따로 두는 대신 하나로 묶은 것은,
 * 알림이 실어 나르는 것이 「무엇이 생겼다 + 그것으로 가는 길」 하나뿐이기 때문이다. 종류가 늘 때마다 nullable 컬럼이 하나씩
 * 늘면 어느 조합이 유효한지를 표만 보고는 알 수 없게 된다.
 */
public enum DoorActivityType {

    /** 다른 사용자가 내 문에 포스트잇을 붙였다. 관련 id 는 포스트잇 id. */
    NEW_POSTIT,

    /** 다른 사용자가 내 문에 낙서를 남겼다. 관련 id 는 낙서 이미지(asset) id. */
    NEW_DOODLE
}
