package umonaz.omnibus.client.kakao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.any;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withUnauthorizedRequest;

import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import umonaz.omnibus.client.kakao.config.KakaoLocalClientConfig;

/**
 * 카카오 호출이 실제로 어떤 요청으로 나가는지 고정한다.
 *
 * <p>세 가지를 본다. 인증 헤더가 붙는가, 검색어가 URL 에 이어 붙지 않고 파라미터로 인코딩되는가, 카카오가 준 오류가 우리 예외로 바뀌는가. 셋 다
 * 「값이 맞는가」가 아니라 「밖으로 무엇이 나가고 무엇이 새지 않는가」의 문제라 응답 매핑 테스트와 따로 둔다.
 */
@DisplayName("KakaoLocalClient")
class KakaoLocalClientTest {

    private static final String REST_API_KEY = "test-rest-api-key";
    private static final String EMPTY_RESULT = "{\"documents\":[],\"meta\":{\"total_count\":0}}";

    private KakaoLocalClient kakaoLocalClient;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        kakaoLocalClient = client(properties(REST_API_KEY));
    }

    private static KakaoLocalProperties properties(final String restApiKey) {
        return new KakaoLocalProperties(restApiKey, null, null, null);
    }

    private KakaoLocalClient client(final KakaoLocalProperties kakaoLocalProperties) {
        // 실제 빈 설정을 그대로 쓴 뒤 요청 팩토리만 목으로 바꾼다. 설정을 테스트에 베껴 쓰면 헤더 검증이 테스트 자신을 확인하게 된다.
        final RestClient.Builder builder = KakaoLocalClientConfig.configure(RestClient.builder(), kakaoLocalProperties);
        server = MockRestServiceServer.bindTo(builder).build();
        return new KakaoLocalClient(builder.build(), kakaoLocalProperties);
    }

    @Test
    @DisplayName("REST API 키를 Authorization 헤더로 보낸다")
    void sendsAuthorizationHeader() {
        server.expect(header(HttpHeaders.AUTHORIZATION, "KakaoAK " + REST_API_KEY))
                .andRespond(withSuccess(EMPTY_RESULT, MediaType.APPLICATION_JSON));

        kakaoLocalClient.searchKeyword("테헤란로 123");

        server.verify();
    }

    @Test
    @DisplayName("검색어를 URL 에 이어 붙이지 않고 query 파라미터로 넘긴다")
    void sendsQueryAsParameter() {
        // 문자열로 이어 붙이면 검색어에 &size=100 을 섞어 카카오로 나가는 파라미터를 호출자가 바꿔 칠 수 있다.
        // 인코딩되어 %26 %3D 로 나가므로 검색어의 & 와 = 는 파라미터 구분자가 되지 못한다.
        server.expect(queryParam("query", "gangnam%26size%3D100"))
                .andExpect(queryParam("size", "15"))
                .andRespond(withSuccess(EMPTY_RESULT, MediaType.APPLICATION_JSON));

        kakaoLocalClient.searchKeyword("gangnam&size=100");

        server.verify();
    }

    @Test
    @DisplayName("중괄호가 든 검색어도 터지지 않는다")
    void sendsQueryContainingCurlyBraces() {
        // 값을 URL 에 그 자리에 적으면 다시 URI 템플릿으로 읽혀, 채울 값이 없다며 IllegalArgumentException 이 난다.
        // 사용자가 「{」 한 글자만 쳐도 500 이 나가던 자리다.
        server.expect(queryParam("query", "%24%7Bjndi%3Aldap%3A%2F%2Fx%7D"))
                .andRespond(withSuccess(EMPTY_RESULT, MediaType.APPLICATION_JSON));

        kakaoLocalClient.searchKeyword("${jndi:ldap://x}");

        server.verify();
    }

    @Test
    @DisplayName("카카오 로컬 키워드 검색 경로로 나간다")
    void callsKeywordSearchPath() {
        server.expect(requestTo(containsString("/v2/local/search/keyword.json")))
                .andRespond(withSuccess(EMPTY_RESULT, MediaType.APPLICATION_JSON));

        kakaoLocalClient.searchKeyword("서울성모병원 장례식장");

        server.verify();
    }

    @Test
    @DisplayName("결과가 없는 정상 응답은 예외가 아니라 빈 목록이다")
    void readsEmptyResultAsEmptyList() {
        server.expect(requestTo(any(String.class))).andRespond(withSuccess(EMPTY_RESULT, MediaType.APPLICATION_JSON));

        assertThat(kakaoLocalClient.searchKeyword("없는장례식장").documents()).isEmpty();
    }

    @Test
    @DisplayName("카카오가 5xx 를 주면 KakaoLocalApiException 으로 바꾼다")
    void translatesServerError() {
        server.expect(requestTo(any(String.class))).andRespond(withServerError());

        assertThatThrownBy(() -> kakaoLocalClient.searchKeyword("테헤란로 123")).isInstanceOf(KakaoLocalApiException.class);
    }

    @Test
    @DisplayName("카카오가 401 을 줘도 응답 본문을 예외 메시지에 싣지 않는다")
    void doesNotCarryUpstreamBody() {
        server.expect(requestTo(any(String.class)))
                .andRespond(withUnauthorizedRequest()
                        .body("{\"errorType\":\"AccessDeniedError\",\"message\":\"invalid app key\"}")
                        .contentType(MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> kakaoLocalClient.searchKeyword("테헤란로 123"))
                .isInstanceOf(KakaoLocalApiException.class)
                .hasMessageNotContaining("invalid app key");
    }

    @Test
    @DisplayName("200 인데 본문이 비면 결과 없음이 아니라 실패로 다룬다")
    void treatsEmptyBodyAsFailure() {
        // 부르는 쪽이 null 을 받아 그 자리에서 NPE 로 터지지 않게 여기서 끊는다.
        server.expect(requestTo(any(String.class))).andRespond(withSuccess().contentType(MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> kakaoLocalClient.searchKeyword("테헤란로 123")).isInstanceOf(KakaoLocalApiException.class);
    }

    @Test
    @DisplayName("REST API 키가 없으면 카카오를 부르지 않고 막는다")
    void doesNotCallWithoutRestApiKey() {
        final KakaoLocalClient unconfigured = client(properties("   "));

        assertThatThrownBy(() -> unconfigured.searchKeyword("테헤란로 123")).isInstanceOf(KakaoLocalApiException.class);

        // 요청이 한 건도 나가지 않아야 한다. 나갔다면 401 을 받으러 다녀오는 셈이다.
        server.verify();
    }

    @Test
    @DisplayName("키가 없을 때의 예외 메시지에 키 값을 싣지 않는다")
    void neverCarriesRestApiKeyInMessage() {
        final KakaoLocalClient configured = client(properties("super-secret-key"));
        server.expect(requestTo(any(String.class))).andRespond(withServerError());

        assertThatThrownBy(() -> configured.searchKeyword("테헤란로 123")).hasMessageNotContaining("super-secret-key");
    }

    @Test
    @DisplayName("설정 객체를 문자열로 찍어도 키가 드러나지 않는다")
    void masksRestApiKeyInToString() {
        // record 의 자동 생성 toString() 은 모든 필드를 찍는다. 로그 한 줄에 키가 통째로 남는 길이다.
        assertThat(properties("super-secret-key").toString())
                .doesNotContain("super-secret-key")
                .contains("****");
        assertThat(properties("  ").toString()).contains("(unset)");
    }

    @Test
    @DisplayName("설정을 주지 않으면 주소·타임아웃 기본값이 채워진다")
    void fillsDefaults() {
        // application.yml 이 gitignore 라 실제 배포에는 키 하나만 들어온다. 나머지가 null 이면 그 자리에서 터진다.
        final KakaoLocalProperties defaults = properties(REST_API_KEY);

        assertThat(defaults.baseUrl()).isEqualTo("https://dapi.kakao.com");
        assertThat(defaults.connectTimeout()).isEqualTo(Duration.ofSeconds(1));
        assertThat(defaults.readTimeout()).isEqualTo(Duration.ofMillis(1500));
    }

    @Test
    @DisplayName("응답 건수를 15건으로 묶는다")
    void limitsResultSize() {
        server.expect(queryParam("size", "15")).andRespond(withSuccess(EMPTY_RESULT, MediaType.APPLICATION_JSON));

        kakaoLocalClient.searchKeyword("장례식장");

        server.verify();
    }
}
