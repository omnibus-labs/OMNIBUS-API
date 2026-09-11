package umonaz.omnibus.client.fcm;

import com.google.auth.oauth2.ServiceAccountCredentials;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

/**
 * FCM 에 보낼 서비스 계정 액세스 토큰을 내준다.
 *
 * <p>토큰 발급과 갱신은 google-auth 라이브러리에 맡긴다. 만료 한 시간짜리 토큰을 캐시해 두고 만료가 가까울 때만 다시
 * 받아 오므로, 발송 한 건마다 OAuth 호출이 붙지 않는다.
 *
 * <p>설정이 비어 있으면 {@link #isEnabled()} 가 거짓이 되고 발송 쪽이 FCM 을 부르지 않는다. 반대로 <b>값이 있는데
 * 읽을 수 없으면 기동을 멈춘다.</b> 잘못 넣은 키로 서버가 뜨면 푸시만 조용히 끊겨, 사용자가 알림이 안 온다고 말하기 전까지
 * 아무도 모른다.
 */
@Slf4j
public class FcmCredentials {

    private static final String MESSAGING_SCOPE = "https://www.googleapis.com/auth/firebase.messaging";

    /** 설정이 비어 있으면 {@code null}. */
    private final ServiceAccountCredentials serviceAccount;

    public FcmCredentials(final FcmProperties fcmProperties) {
        this.serviceAccount = load(fcmProperties.credentials());
        if (Objects.isNull(serviceAccount)) {
            log.warn("[Fcm] omnibus.fcm.credentials 가 비어 있어 푸시를 보내지 않습니다.");
        }
    }

    public boolean isEnabled() {
        return Objects.nonNull(serviceAccount);
    }

    public String projectId() {
        return serviceAccount.getProjectId();
    }

    /**
     * 유효한 액세스 토큰. 만료가 가까우면 이 호출에서 갱신한다.
     *
     * @throws IllegalStateException 토큰을 받아 오지 못한 경우
     */
    public String accessToken() {
        try {
            serviceAccount.refreshIfExpired();
            return serviceAccount.getAccessToken().getTokenValue();
        } catch (final IOException e) {
            throw new IllegalStateException(
                    "fcm access token refresh failed: " + e.getClass().getSimpleName());
        }
    }

    /**
     * base64 로 넣은 서비스 계정 JSON 을 읽는다.
     *
     * <p>실패해도 원인 예외를 붙이지 않는다. 파서가 내는 메시지에 입력 조각이 실릴 수 있고, 그 입력이 개인키다.
     */
    private static ServiceAccountCredentials load(final String encoded) {
        if (!StringUtils.hasText(encoded)) {
            return null;
        }
        try {
            final byte[] json = Base64.getDecoder().decode(encoded.strip());
            return (ServiceAccountCredentials) ServiceAccountCredentials.fromStream(new ByteArrayInputStream(json))
                    .createScoped(MESSAGING_SCOPE);
        } catch (final IllegalArgumentException | IOException | ClassCastException e) {
            throw new IllegalStateException("omnibus.fcm.credentials 를 서비스 계정 JSON(base64)으로 읽지 못했습니다. cause="
                    + e.getClass().getSimpleName());
        }
    }
}
