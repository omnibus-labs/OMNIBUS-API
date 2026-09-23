package umonaz.omnibus.client.fcm;

/** 기기 한 대에 보낸 결과. 호출부가 토큰을 지울지만 가르면 되도록 세 갈래로 접는다. */
public enum FcmSendResult {

    /** FCM 이 받았다. 기기에 닿았다는 뜻은 아니다 — 꺼진 기기는 켜질 때 받는다. */
    SENT,

    /** 이 토큰은 더 쓸 수 없다. 앱을 지웠거나, 토큰이 갈렸거나, 다른 Firebase 프로젝트의 토큰이다. 지워야 한다. */
    INVALID_TOKEN,

    /** 일시 장애·할당량·우리 쪽 인증 문제. 토큰은 멀쩡할 수 있어 지우지 않는다. */
    FAILED
}
