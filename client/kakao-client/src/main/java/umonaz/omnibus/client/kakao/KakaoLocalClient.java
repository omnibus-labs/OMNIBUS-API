package umonaz.omnibus.client.kakao;

import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import umonaz.omnibus.client.kakao.config.KakaoLocalClientConfig;

@Component
@Slf4j
public class KakaoLocalClient {

    private static final String KEYWORD_SEARCH_PATH = "/v2/local/search/keyword.json";

    private static final int SEARCH_SIZE = 15;

    private static final String QUERY_VARIABLE_NAME = "query";

    private static final String QUERY_TEMPLATE_VARIABLE = "{" + QUERY_VARIABLE_NAME + "}";

    private final RestClient restClient;
    private final KakaoLocalProperties kakaoLocalProperties;

    public KakaoLocalClient(
            @Qualifier(KakaoLocalClientConfig.REST_CLIENT_BEAN_NAME) final RestClient restClient,
            final KakaoLocalProperties kakaoLocalProperties) {
        this.restClient = restClient;
        this.kakaoLocalProperties = kakaoLocalProperties;
    }

    public KakaoKeywordSearchResponse searchKeyword(final String query) {
        return get(KEYWORD_SEARCH_PATH, query, KakaoKeywordSearchResponse.class);
    }

    private <T> T get(final String path, final String query, final Class<T> responseType) {
        if (!kakaoLocalProperties.hasRestApiKey()) {
            log.error("[KakaoLocal] REST API 키가 설정되지 않았습니다. omnibus.kakao.local.rest-api-key 를 확인하세요.");
            throw new KakaoLocalApiException("kakao rest api key is not configured");
        }

        try {
            final T body = restClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path(path)
                            .queryParam("query", QUERY_TEMPLATE_VARIABLE)
                            .queryParam("size", SEARCH_SIZE)
                            .build(Map.of(QUERY_VARIABLE_NAME, query)))
                    .retrieve()
                    .body(responseType);

            if (Objects.isNull(body)) {
                throw new KakaoLocalApiException("kakao local api responded with an empty body");
            }

            return body;
        } catch (final HttpStatusCodeException e) {
            log.error("[KakaoLocal] {} 호출이 {} 로 실패했습니다.", path, e.getStatusCode());
            throw new KakaoLocalApiException("kakao local api responded " + e.getStatusCode());
        } catch (final RestClientException e) {
            log.error("[KakaoLocal] {} 호출에 실패했습니다. cause={}", path, e.getClass().getSimpleName());
            throw new KakaoLocalApiException("kakao local api call failed");
        }
    }
}
