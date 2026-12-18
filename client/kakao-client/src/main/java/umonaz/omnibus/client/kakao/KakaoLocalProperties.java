package umonaz.omnibus.client.kakao;

import java.time.Duration;
import java.util.Objects;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@ConfigurationProperties(prefix = "omnibus.kakao.local")
public record KakaoLocalProperties(String restApiKey, String baseUrl, Duration connectTimeout, Duration readTimeout) {

    private static final String DEFAULT_BASE_URL = "https://dapi.kakao.com";

    private static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(1);

    private static final Duration DEFAULT_READ_TIMEOUT = Duration.ofMillis(1500);

    public KakaoLocalProperties {
        baseUrl = StringUtils.hasText(baseUrl) ? baseUrl : DEFAULT_BASE_URL;
        connectTimeout = Objects.isNull(connectTimeout) ? DEFAULT_CONNECT_TIMEOUT : connectTimeout;
        readTimeout = Objects.isNull(readTimeout) ? DEFAULT_READ_TIMEOUT : readTimeout;
    }

    public boolean hasRestApiKey() {
        return StringUtils.hasText(restApiKey);
    }

    @Override
    public String toString() {
        return "KakaoLocalProperties[restApiKey=%s, baseUrl=%s, connectTimeout=%s, readTimeout=%s]"
                .formatted(hasRestApiKey() ? "****" : "(unset)", baseUrl, connectTimeout, readTimeout);
    }

    public String authorizationHeader() {
        return "KakaoAK " + restApiKey;
    }
}
