package umonaz.omnibus.client.admob;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@ConfigurationProperties(prefix = "omnibus.admob.ssv")
public record AdMobSsvProperties(
        String baseUrl,
        String verifierKeysPath,
        Duration connectTimeout,
        Duration readTimeout,
        Duration keyCacheTtl,
        List<String> allowedAdUnits) {

    private static final String DEFAULT_BASE_URL = "https://www.gstatic.com";

    private static final String DEFAULT_VERIFIER_KEYS_PATH = "/admob/reward/verifier-keys.json";

    private static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(2);

    private static final Duration DEFAULT_READ_TIMEOUT = Duration.ofSeconds(3);

    private static final Duration DEFAULT_KEY_CACHE_TTL = Duration.ofHours(6);

    public AdMobSsvProperties {
        baseUrl = StringUtils.hasText(baseUrl) ? baseUrl : DEFAULT_BASE_URL;
        verifierKeysPath = StringUtils.hasText(verifierKeysPath) ? verifierKeysPath : DEFAULT_VERIFIER_KEYS_PATH;
        connectTimeout = Objects.isNull(connectTimeout) ? DEFAULT_CONNECT_TIMEOUT : connectTimeout;
        readTimeout = Objects.isNull(readTimeout) ? DEFAULT_READ_TIMEOUT : readTimeout;
        keyCacheTtl = Objects.isNull(keyCacheTtl) ? DEFAULT_KEY_CACHE_TTL : keyCacheTtl;
        allowedAdUnits = Objects.isNull(allowedAdUnits)
                ? List.of()
                : allowedAdUnits.stream()
                        .filter(StringUtils::hasText)
                        .map(AdMobSsvProperties::unitNumber)
                        .toList();
    }

    public boolean allowsAdUnit(final String adUnit) {
        if (allowedAdUnits.isEmpty()) {
            return true;
        }
        return StringUtils.hasText(adUnit) && allowedAdUnits.contains(unitNumber(adUnit));
    }

    private static String unitNumber(final String adUnit) {
        final String trimmed = adUnit.trim();
        return trimmed.substring(trimmed.lastIndexOf('/') + 1);
    }
}
