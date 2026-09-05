package umonaz.omnibus.client.kakao;

import java.time.Duration;
import java.util.Objects;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

/**
 * 카카오 로컬 API 접속 설정.
 *
 * <p>REST API 키는 서버에서만 들고 있는다. 앱이 직접 카카오를 부르던 시절에는 키가 앱 번들에 실려 나가 뜯어보면 그대로 읽혔고, 회수하려면 앱을 새로
 * 배포해야 했다. 지금은 이 서버만 키를 알고, 유출되면 값 하나를 갈아 끼우고 재배포하면 끝난다.
 *
 * <p>{@code application.yml} 은 이 저장소에서 통째로 gitignore 대상이라({@code .gitignore}) 키를 코드에 적을 자리가 없다.
 * 그래서 값이 없어도 뜨게 두고, 실제 호출 시점에 {@link KakaoLocalClient} 가 막는다. 환경변수
 * {@code OMNIBUS_KAKAO_LOCAL_REST_API_KEY} 하나만 주면 yml 없이도 바인딩된다.
 *
 * <p>키를 제외한 나머지는 코드에 기본값을 둔다. 배포마다 손으로 맞춰야 하는 값이 적을수록 환경 간 동작이 갈릴 자리가 줄어든다.
 */
@ConfigurationProperties(prefix = "omnibus.kakao.local")
public record KakaoLocalProperties(String restApiKey, String baseUrl, Duration connectTimeout, Duration readTimeout) {

    private static final String DEFAULT_BASE_URL = "https://dapi.kakao.com";

    /** 연결까지 1초. 국내 API 이고, 연결이 1초 안에 되지 않으면 그날은 되지 않는다. */
    private static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(1);

    /**
     * 응답까지 1.5초.
     *
     * <p>상한을 두지 않으면 카카오가 늦어질 때 서블릿 스레드가 그만큼 묶인다. 검색은 사용자가 타자를 칠 때마다 들어오는 요청이라, 한 번 밀리기 시작하면
     * 밀린 요청이 스레드 풀을 채우고 이 API 와 무관한 화면까지 함께 멈춘다.
     *
     * <p>값은 실측해서 정했다(2026-09-05, 40회). 카카오 응답은 p50 120ms, p99 176ms, 최대 176ms 였다. 1.5초는 그
     * 최대값의 여덟 배가 넘어 정상 요청을 자를 여지가 없으면서, 카카오가 응답을 멈췄을 때 <b>요청 하나가 스레드를 붙잡는 시간</b>을 그만큼으로
     * 묶는다.
     *
     * <p>이 값이 곧 장애 시 흡수량이다. 톰캣 기본 200 스레드 기준 3초면 초당 67건, 1.5초면 초당 133건까지 카카오가 죽은 채로도
     * 다른 API 가 함께 멈추지 않는다. 정상 트래픽에 손해가 없으므로 짧은 쪽을 골랐다.
     */
    private static final Duration DEFAULT_READ_TIMEOUT = Duration.ofMillis(1500);

    public KakaoLocalProperties {
        baseUrl = StringUtils.hasText(baseUrl) ? baseUrl : DEFAULT_BASE_URL;
        connectTimeout = Objects.isNull(connectTimeout) ? DEFAULT_CONNECT_TIMEOUT : connectTimeout;
        readTimeout = Objects.isNull(readTimeout) ? DEFAULT_READ_TIMEOUT : readTimeout;
    }

    public boolean hasRestApiKey() {
        return StringUtils.hasText(restApiKey);
    }

    /**
     * 키를 가린 문자열 표현.
     *
     * <p>record 는 {@code toString()} 을 모든 필드로 자동 생성한다. 누군가 이 설정 객체를 로그에 한 줄 찍는 순간 REST 키가
     * 그대로 남고, 자동 생성이라 그 자리를 코드에서 눈으로 찾기 어렵다. 실제로 지금 로그에 찍는 곳은 없지만, 없어서 안전한 것과 찍어도 안전한 것은
     * 다르다.
     */
    @Override
    public String toString() {
        return "KakaoLocalProperties[restApiKey=%s, baseUrl=%s, connectTimeout=%s, readTimeout=%s]"
                .formatted(hasRestApiKey() ? "****" : "(unset)", baseUrl, connectTimeout, readTimeout);
    }

    /**
     * {@code Authorization} 헤더 값.
     *
     * <p>키를 문자열로 꺼내 쓰는 자리를 여기 하나로 모은다. 호출하는 쪽이 키 자체를 만질 일이 없어야 실수로 로그나 예외 메시지에 실리지 않는다.
     */
    public String authorizationHeader() {
        return "KakaoAK " + restApiKey;
    }
}
