package umonaz.omnibus.client.kakao.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import umonaz.omnibus.client.kakao.KakaoLocalProperties;

/**
 * 카카오 로컬 API 전용 {@code RestClient}.
 *
 * <p>공용 {@code WebClient}(NICE 본인인증이 쓴다)를 함께 쓰지 않고 따로 만든다. 타임아웃과 인증 헤더가 붙는 클라이언트라, 공용 빈에 얹으면
 * 이 API 때문에 정한 값이 본인인증 호출에도 걸린다.
 *
 * <p>{@code Authorization} 을 기본 헤더로 박아 둔다. 호출하는 쪽마다 헤더를 조립하면 키를 문자열로 다루는 자리가 그만큼 늘어난다.
 */
@Configuration
@EnableConfigurationProperties(KakaoLocalProperties.class)
public class KakaoLocalClientConfig {

    public static final String REST_CLIENT_BEAN_NAME = "kakaoLocalRestClient";

    @Bean(REST_CLIENT_BEAN_NAME)
    RestClient kakaoLocalRestClient(
            final RestClient.Builder restClientBuilder, final KakaoLocalProperties kakaoLocalProperties) {
        return configure(restClientBuilder, kakaoLocalProperties).build();
    }

    /**
     * 주소·인증 헤더·타임아웃을 얹은 빌더를 준다.
     *
     * <p>빈을 만드는 자리에서 곧장 {@code build()} 하지 않고 빌더를 한 번 거친다. 테스트가 같은 설정 위에
     * {@code MockRestServiceServer} 를 물릴 수 있어야, 「인증 헤더가 붙는가」와 「검색어가 이어 붙지 않고 인코딩되는가」를
     * 설정을 베껴 쓰지 않고 실제 설정으로 확인할 수 있다.
     */
    public static RestClient.Builder configure(
            final RestClient.Builder restClientBuilder, final KakaoLocalProperties kakaoLocalProperties) {
        final ClientHttpRequestFactorySettings settings = ClientHttpRequestFactorySettings.defaults()
                .withConnectTimeout(kakaoLocalProperties.connectTimeout())
                .withReadTimeout(kakaoLocalProperties.readTimeout());

        return restClientBuilder
                .baseUrl(kakaoLocalProperties.baseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, kakaoLocalProperties.authorizationHeader())
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(settings));
    }
}
