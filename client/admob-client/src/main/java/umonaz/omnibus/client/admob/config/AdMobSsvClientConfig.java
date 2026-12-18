package umonaz.omnibus.client.admob.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import umonaz.omnibus.client.admob.AdMobSsvProperties;

@Configuration
@EnableConfigurationProperties(AdMobSsvProperties.class)
@Slf4j
public class AdMobSsvClientConfig {

    public static final String REST_CLIENT_BEAN_NAME = "adMobSsvRestClient";

    public AdMobSsvClientConfig(final AdMobSsvProperties adMobSsvProperties) {
        if (adMobSsvProperties.allowedAdUnits().isEmpty()) {
            log.warn("[AdMobSsv] omnibus.admob.ssv.allowed-ad-units 가 비어 있어 모든 ad unit 의 콜백을 리워드로 받습니다.");
        }
    }

    @Bean(REST_CLIENT_BEAN_NAME)
    RestClient adMobSsvRestClient(
            final RestClient.Builder restClientBuilder, final AdMobSsvProperties adMobSsvProperties) {
        return configure(restClientBuilder, adMobSsvProperties).build();
    }

    public static RestClient.Builder configure(
            final RestClient.Builder restClientBuilder, final AdMobSsvProperties adMobSsvProperties) {
        final ClientHttpRequestFactorySettings settings = ClientHttpRequestFactorySettings.defaults()
                .withConnectTimeout(adMobSsvProperties.connectTimeout())
                .withReadTimeout(adMobSsvProperties.readTimeout());

        return restClientBuilder
                .baseUrl(adMobSsvProperties.baseUrl())
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(settings));
    }
}
