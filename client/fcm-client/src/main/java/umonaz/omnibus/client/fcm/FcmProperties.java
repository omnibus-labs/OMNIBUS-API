package umonaz.omnibus.client.fcm;

import java.time.Duration;
import java.util.Objects;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@ConfigurationProperties(prefix = "omnibus.fcm")
public record FcmProperties(String credentials, String baseUrl, Duration connectTimeout, Duration readTimeout) {

    private static final String DEFAULT_BASE_URL = "https://fcm.googleapis.com";

    private static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(2);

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
