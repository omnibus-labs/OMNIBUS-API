package umonaz.omnibus.client.admob;

import java.time.Duration;
import java.util.Objects;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

/**
 * AdMob 서버 사이드 검증(SSV) 공개키 조회 설정.
 *
 * <p>인증 키가 없다. SSV 는 Google 이 서명한 것을 우리가 <b>검증</b>하는 방향이라, 우리가 Google 에 보낼 비밀이
 * 없다. 공개키 목록은 이름 그대로 공개되어 있어 누구나 받을 수 있다. 카카오 로컬 API 처럼 키를 감출 자리가
 * 없으므로 이 설정은 통째로 기본값으로 돌고, 배포마다 손으로 맞출 값이 없다.
 *
 * <p>{@code application.yml} 이 이 저장소에서 gitignore 대상이라 값을 코드 밖에 둘 수가 없다. 그래서 주소도
 * 타임아웃도 기본값을 여기 적는다. Google 이 주소를 바꾸는 날에만 설정으로 덮으면 된다.
 */
@ConfigurationProperties(prefix = "omnibus.admob.ssv")
public record AdMobSsvProperties(
        String baseUrl, String verifierKeysPath, Duration connectTimeout, Duration readTimeout, Duration keyCacheTtl) {

    private static final String DEFAULT_BASE_URL = "https://www.gstatic.com";

    /** Google 이 SSV 서명에 쓰는 공개키 목록. key_id 로 찾아 쓴다. */
    private static final String DEFAULT_VERIFIER_KEYS_PATH = "/admob/reward/verifier-keys.json";

    private static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(2);

    private static final Duration DEFAULT_READ_TIMEOUT = Duration.ofSeconds(3);

    /**
     * 받아 둔 공개키를 다시 받아 오기까지의 시간.
     *
     * <p>Google 은 키를 자주 갈지 않는다. 짧게 두면 콜백 하나마다 외부 호출이 붙고, 길게 두면 키가 바뀐 뒤
     * 그만큼 검증이 막힌다. 캐시에 없는 {@code key_id} 가 오면 이 주기와 무관하게 한 번 더 받아 오므로
     * (자세한 이유는 {@link AdMobVerifierKeyStore}), 이 값은 「가만히 있어도 언젠가 갱신되는」 하한일 뿐이다.
     */
    private static final Duration DEFAULT_KEY_CACHE_TTL = Duration.ofHours(6);

    public AdMobSsvProperties {
        baseUrl = StringUtils.hasText(baseUrl) ? baseUrl : DEFAULT_BASE_URL;
        verifierKeysPath = StringUtils.hasText(verifierKeysPath) ? verifierKeysPath : DEFAULT_VERIFIER_KEYS_PATH;
        connectTimeout = Objects.isNull(connectTimeout) ? DEFAULT_CONNECT_TIMEOUT : connectTimeout;
        readTimeout = Objects.isNull(readTimeout) ? DEFAULT_READ_TIMEOUT : readTimeout;
        keyCacheTtl = Objects.isNull(keyCacheTtl) ? DEFAULT_KEY_CACHE_TTL : keyCacheTtl;
    }
}
