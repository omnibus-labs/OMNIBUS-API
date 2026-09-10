package umonaz.omnibus.client.fcm;

import java.util.Map;

/**
 * 기기 한 대에 보낼 알림 내용.
 *
 * <p>잠금화면에 그대로 뜨는 {@code title}·{@code body} 와, 탭했을 때 앱이 읽는 {@code data} 로 나뉜다. 플랫폼별 설정
 * (우선순위·채널·사운드·TTL)은 모든 알림이 같아 여기 두지 않고 {@link FcmClient} 가 붙인다.
 *
 * @param title 알림 제목
 * @param body 알림 본문
 * @param data 앱이 화면 이동에 쓰는 값. FCM 은 문자열 값만 받는다
 */
public record FcmMessage(String title, String body, Map<String, String> data) {

    public FcmMessage {
        data = Map.copyOf(data);
    }
}
