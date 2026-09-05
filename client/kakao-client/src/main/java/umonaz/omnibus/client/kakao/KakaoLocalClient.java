package umonaz.omnibus.client.kakao;

import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import umonaz.omnibus.client.kakao.config.KakaoLocalClientConfig;

/**
 * 카카오 로컬 API 호출 창구.
 *
 * <p>REST API 키를 아는 유일한 자리다. 키는 {@link KakaoLocalClientConfig} 가 {@code RestClient} 의 기본 헤더에 한 번 박아
 * 두므로 이 클래스도 값 자체를 만지지 않는다. 만질 일이 없으면 로그·예외 메시지에 실릴 일도 없다.
 *
 * <p>검색어는 항상 {@code queryParam} 으로 넘긴다. 문자열을 이어 붙여 URL 을 만들면 {@code &size=100} 같은 값을 검색어에 섞어
 * 카카오에 보내는 파라미터를 호출자가 바꿔 칠 수 있다.
 */
@Component
@Slf4j
public class KakaoLocalClient {

    private static final String ADDRESS_SEARCH_PATH = "/v2/local/search/address.json";
    private static final String KEYWORD_SEARCH_PATH = "/v2/local/search/keyword.json";

    /**
     * 한 번에 받아 올 최대 건수.
     *
     * <p>카카오 상한은 30 이지만 15 로 줄여 둔다. 앱의 검색 목록은 타자 한 번마다 다시 그려지므로 아래로 길게 내려가는 결과가 쓸모없고, 응답 크기가
     * 호출자 입장에서 예측 가능한 편이 낫다.
     */
    private static final int SEARCH_SIZE = 15;

    private final RestClient restClient;
    private final KakaoLocalProperties kakaoLocalProperties;

    public KakaoLocalClient(
            @Qualifier(KakaoLocalClientConfig.REST_CLIENT_BEAN_NAME) final RestClient restClient,
            final KakaoLocalProperties kakaoLocalProperties) {
        this.restClient = restClient;
        this.kakaoLocalProperties = kakaoLocalProperties;
    }

    /** 도로명·지번 주소로 찾는다. 「테헤란로 123」, 「역삼동」. */
    public KakaoAddressSearchResponse searchAddress(final String query) {
        return get(ADDRESS_SEARCH_PATH, query, KakaoAddressSearchResponse.class);
    }

    /** 장소 이름으로 찾는다. 「서울성모병원 장례식장」처럼 주소가 아닌 말이 들어왔을 때 쓴다. */
    public KakaoKeywordSearchResponse searchKeyword(final String query) {
        return get(KEYWORD_SEARCH_PATH, query, KakaoKeywordSearchResponse.class);
    }

    private <T> T get(final String path, final String query, final Class<T> responseType) {
        if (!kakaoLocalProperties.hasRestApiKey()) {
            // 키가 없으면 카카오는 401 을 준다. 굳이 나갔다 오지 않고 여기서 끊어, 로그에 「설정이 빠졌다」가 남게 한다.
            log.error("[KakaoLocal] REST API 키가 설정되지 않았습니다. omnibus.kakao.local.rest-api-key 를 확인하세요.");
            throw new KakaoLocalApiException("kakao rest api key is not configured");
        }

        try {
            final T body = restClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path(path)
                            .queryParam("query", query)
                            .queryParam("size", SEARCH_SIZE)
                            .build())
                    .retrieve()
                    .body(responseType);

            if (Objects.isNull(body)) {
                // 200 인데 본문이 없다. 검색 API 에서는 정상이 아니라, 「결과 없음」과 구분해 실패로 다룬다.
                // 여기서 막지 않으면 부르는 쪽이 null 을 받아 그 자리에서 NPE 로 터진다.
                throw new KakaoLocalApiException("kakao local api responded with an empty body");
            }

            return body;
        } catch (final HttpStatusCodeException e) {
            // 상태 코드만 적는다. getMessage() 에는 카카오 응답 본문이 붙어 있어 그대로 남기면 무엇이 실릴지 이 코드가 보증할 수 없다.
            log.error("[KakaoLocal] {} 호출이 {} 로 실패했습니다.", path, e.getStatusCode());
            throw new KakaoLocalApiException("kakao local api responded " + e.getStatusCode());
        } catch (final RestClientException e) {
            // 타임아웃·DNS·커넥션 계열. 검색어가 섞일 자리가 없는 메시지라 클래스 이름만 남긴다.
            log.error("[KakaoLocal] {} 호출에 실패했습니다. cause={}", path, e.getClass().getSimpleName());
            throw new KakaoLocalApiException("kakao local api call failed");
        }
    }
}
