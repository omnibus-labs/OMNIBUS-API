package umonaz.omnibus.client.fcm;

import java.time.Duration;
import java.util.Objects;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

/**
 * FCM HTTP v1 발송 설정.
 *
 * <p>배포마다 손으로 넣을 값은 {@code credentials} 하나다. Firebase 콘솔에서 받은 서비스 계정 JSON 을 base64 로 넣는다.
 * 파일 경로({@code GOOGLE_APPLICATION_CREDENTIALS})로 받지 않는 것은 배포가 {@code application.yml} 을 시크릿으로 통째로
 * 주입하기 때문이다 — 값 하나를 더 넣는 것으로 끝나고 컨테이너에 파일을 따로 심지 않아도 된다. dev(aunai-dev)와
 * prod(aunai-prod)는 이 값만 다르다. 프로젝트 id 는 JSON 안에 있어 따로 받지 않는다.
 *
 * <p>비어 있으면 발송을 끈다({@link FcmCredentials#isEnabled()}). 로컬과 테스트는 Firebase 없이 뜬다.
 *
 * <p>{@link #toString()} 이 자격증명을 가린다. 레코드의 기본 {@code toString} 은 모든 필드를 그대로 찍는데, 설정 바인딩
 * 오류 메시지와 디버그 로그가 설정 객체를 통째로 찍는다. 서비스 계정 키가 로그로 나가면 그 키로 우리 앱 사용자 전원에게
 * 푸시를 보낼 수 있다.
 */
@ConfigurationProperties(prefix = "omnibus.fcm")
public record FcmProperties(String credentials, String baseUrl, Duration connectTimeout, Duration readTimeout) {

    private static final String DEFAULT_BASE_URL = "https://fcm.googleapis.com";

    private static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(2);

    /** 발송은 사용자가 기다리는 요청이 아니라 커밋 뒤 별도 스레드에서 돈다. 넉넉히 두되 한 건이 풀을 오래 붙잡지 않게 묶는다. */
    private static final Duration DEFAULT_READ_TIMEOUT = Duration.ofSeconds(5);

    public FcmProperties {
        baseUrl = StringUtils.hasText(baseUrl) ? baseUrl : DEFAULT_BASE_URL;
        connectTimeout = Objects.isNull(connectTimeout) ? DEFAULT_CONNECT_TIMEOUT : connectTimeout;
        readTimeout = Objects.isNull(readTimeout) ? DEFAULT_READ_TIMEOUT : readTimeout;
    }

    @Override
    public String toString() {
        return "FcmProperties[credentials=" + (StringUtils.hasText(credentials) ? "***" : "<none>")
                + ", baseUrl=" + baseUrl
                + ", connectTimeout=" + connectTimeout
                + ", readTimeout=" + readTimeout
                + "]";
    }
}
