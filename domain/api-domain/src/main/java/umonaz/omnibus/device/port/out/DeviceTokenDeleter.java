package umonaz.omnibus.device.port.out;

import java.util.UUID;

/**
 * 사용자의 기기 FCM 토큰을 모두 지운다.
 *
 * <p>로그아웃이 쓴다. 로그아웃은 refresh token 을 지워 전 기기를 한꺼번에 내보내는데, 기기 토큰이 남으면 로그아웃한
 * 기기의 잠금화면에 그 계정의 알림이 계속 뜬다. 앱이 로그아웃 직전에 해제 API 를 부르지만 네트워크가 끊기거나 앱이
 * 먼저 종료되면 그 호출은 오지 않는다. 서버 쪽에서 한 번 더 닫는다.
 */
public interface DeviceTokenDeleter {

    public void deleteAllByUserId(final UUID userId);
}
