package umonaz.omnibus.client.kakao.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import umonaz.omnibus.client.kakao.KakaoLocalProperties;

@Configuration
@EnableConfigurationProperties(KakaoLocalProperties.class)
public class KakaoLocalClientConfig {

    public static final String REST_CLIENT_BEAN_NAME = "kakaoLocalRestClient";

    @Bean(REST_CLIENT_BEAN_NAME)
    RestClient kakaoLocalRestClient(
            final RestClient.Builder restClientBuilder, final KakaoLocalProperties kakaoLocalProperties) {
        return configure(restClientBuilder, kakaoLocalProperties).build();
    }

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
