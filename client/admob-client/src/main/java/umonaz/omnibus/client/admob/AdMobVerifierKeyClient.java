package umonaz.omnibus.client.admob;

import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import umonaz.omnibus.client.admob.config.AdMobSsvClientConfig;

@Component
@Slf4j
public class AdMobVerifierKeyClient {

    private final RestClient restClient;
    private final AdMobSsvProperties adMobSsvProperties;

    public AdMobVerifierKeyClient(
            @Qualifier(AdMobSsvClientConfig.REST_CLIENT_BEAN_NAME) final RestClient restClient,
            final AdMobSsvProperties adMobSsvProperties) {
        this.restClient = restClient;
        this.adMobSsvProperties = adMobSsvProperties;
    }

    public AdMobVerifierKeysResponse fetchVerifierKeys() {
        final String path = adMobSsvProperties.verifierKeysPath();
        try {
            final AdMobVerifierKeysResponse body =
                    restClient.get().uri(path).retrieve().body(AdMobVerifierKeysResponse.class);

            if (Objects.isNull(body) || body.keys().isEmpty()) {
                throw new AdMobSsvApiException("admob verifier keys response has no keys");
            }

            return body;
        } catch (final HttpStatusCodeException e) {
            log.error("[AdMobSsv] 공개키 조회가 {} 로 실패했습니다. path={}", e.getStatusCode(), path);
            throw new AdMobSsvApiException("admob verifier keys responded " + e.getStatusCode());
        } catch (final RestClientException e) {
            log.error(
                    "[AdMobSsv] 공개키 조회에 실패했습니다. path={} cause={}",
                    path,
                    e.getClass().getSimpleName());
            throw new AdMobSsvApiException("admob verifier keys call failed");
        }
    }
}
