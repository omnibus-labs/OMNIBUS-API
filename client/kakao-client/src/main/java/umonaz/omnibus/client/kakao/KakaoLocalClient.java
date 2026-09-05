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

/**
 * 카카오 로컬 API 호출 창구.
 *
 * <p>REST API 키를 아는 유일한 자리다. 키는 {@link KakaoLocalClientConfig} 가 {@code RestClient} 의 기본 헤더에 한 번 박아
 * 두므로 이 클래스도 값 자체를 만지지 않는다. 만질 일이 없으면 로그·예외 메시지에 실릴 일도 없다.
 *
 * <p>검색어는 항상 URI 변수로 넘긴다. 문자열을 이어 붙여 URL 을 만들면 {@code &size=100} 같은 값을 검색어에 섞어 카카오에 보내는
 * 파라미터를 호출자가 바꿔 칠 수 있고, 값을 그 자리에 바로 적으면 중괄호가 든 검색어가 URI 템플릿으로 해석돼 터진다.
 */
@Component
@Slf4j
public class KakaoLocalClient {

    private static final String KEYWORD_SEARCH_PATH = "/v2/local/search/keyword.json";

    /**
     * 한 번에 받아 올 최대 건수.
     *
     * <p>카카오 상한은 30 이지만 15 로 줄여 둔다. 앱의 검색 목록은 타자 한 번마다 다시 그려지므로 아래로 길게 내려가는 결과가 쓸모없고, 응답 크기가
     * 호출자 입장에서 예측 가능한 편이 낫다.
     */
    private static final int SEARCH_SIZE = 15;

    /**
     * 검색어를 실어 보낼 URI 변수 이름과 자리.
     *
     * <p>값을 {@code queryParam("query", 검색어)} 로 그 자리에 바로 적으면 안 된다. 적힌 문자열이 다시 URI 템플릿으로 읽혀,
     * 중괄호가 든 검색어({@code ${jndi:ldap://x}}, {@code {}})가 「값을 채워야 할 변수」로 해석되고 채울 값이 없어
     * {@code IllegalArgumentException} 으로 터진다. 사용자가 여는 중괄호 한 글자만 쳐도 500 이 나가던 자리다.
     *
     * <p>변수로 넘기면 값은 채워 넣을 대상일 뿐 다시 템플릿으로 읽히지 않는다. 인코딩은 그대로 걸려, 검색어에 섞인
     * {@code &} 와 {@code =} 는 여전히 {@code %26} {@code %3D} 로 나간다.
     */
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

    /**
     * 장소 이름으로 찾는다. 「서울성모병원 장례식장」, 「부산 장례식장」.
     *
     * <p>주소 검색({@code address.json})은 두지 않는다. 그쪽은 주소 문자열을 돌려주는데 이 서비스가 고르게 하려는 것은 장소이고, 장소
     * 이름은 주소가 아니라 주소 검색으로는 한 곳도 걸리지 않는다.
     */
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
                            .queryParam("query", QUERY_TEMPLATE_VARIABLE)
                            .queryParam("size", SEARCH_SIZE)
                            .build(Map.of(QUERY_VARIABLE_NAME, query)))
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
