package umonaz.omnibus.client.admob;

import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import umonaz.omnibus.client.admob.config.AdMobSsvClientConfig;

/**
 * Google 이 공개한 AdMob SSV 서명 검증용 공개키를 받아 오는 창구.
 *
 * <p>받아 오기만 한다. 캐시와 재조회 판단은 {@link AdMobVerifierKeyStore} 가 한다. 나눠 둔 것은 「언제 다시
 * 받을지」가 정책이고 「어떻게 받을지」가 통신이기 때문이다. 캐시 규칙을 고칠 때 HTTP 코드를 건드리지 않는다.
 */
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

    /**
     * 공개키 목록을 받아 온다.
     *
     * @throws AdMobSsvApiException 받아 오지 못했거나 본문이 비어 있는 경우
     */
    public AdMobVerifierKeysResponse fetchVerifierKeys() {
        final String path = adMobSsvProperties.verifierKeysPath();
        try {
            final AdMobVerifierKeysResponse body =
                    restClient.get().uri(path).retrieve().body(AdMobVerifierKeysResponse.class);

            if (Objects.isNull(body) || body.keys().isEmpty()) {
                // 200 인데 키가 없다. 이대로 캐시에 넣으면 이후 모든 검증이 「모르는 key_id」로 떨어진다.
                throw new AdMobSsvApiException("admob verifier keys response has no keys");
            }

            return body;
        } catch (final HttpStatusCodeException e) {
            log.error("[AdMobSsv] 공개키 조회가 {} 로 실패했습니다. path={}", e.getStatusCode(), path);
            throw new AdMobSsvApiException("admob verifier keys responded " + e.getStatusCode());
        } catch (final RestClientException e) {
            // 타임아웃·DNS·커넥션 계열. 메시지에 무엇이 실릴지 이 코드가 보증할 수 없어 클래스 이름만 남긴다.
            log.error(
                    "[AdMobSsv] 공개키 조회에 실패했습니다. path={} cause={}",
                    path,
                    e.getClass().getSimpleName());
            throw new AdMobSsvApiException("admob verifier keys call failed");
        }
    }
}
