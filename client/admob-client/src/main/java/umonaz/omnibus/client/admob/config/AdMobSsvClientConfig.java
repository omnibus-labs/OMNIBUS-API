package umonaz.omnibus.client.admob.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import umonaz.omnibus.client.admob.AdMobSsvProperties;

/**
 * AdMob 공개키 조회 전용 {@code RestClient}.
 *
 * <p>공용 클라이언트에 얹지 않는 것은 타임아웃 때문이다. 이 호출은 Google SSV 콜백을 처리하는 도중에 일어나고,
 * 콜백은 사용자가 기다리는 요청이 아니라 늦어도 되는 대신 <b>막히면 안 되는</b> 경로다. 다른 API 때문에 정한
 * 값이 여기에 걸리거나 그 반대가 되지 않도록 나눠 둔다. 카카오 로컬 클라이언트와 같은 이유·같은 모양이다.
 */
@Configuration
@EnableConfigurationProperties(AdMobSsvProperties.class)
@Slf4j
public class AdMobSsvClientConfig {

    public static final String REST_CLIENT_BEAN_NAME = "adMobSsvRestClient";

    /** 허용 ad unit 을 비워 둔 환경을 기동 로그로 드러낸다. 비어 있으면 다른 AdMob 앱의 콜백도 리워드가 된다. */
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

    /**
     * 주소와 타임아웃을 얹은 빌더를 준다.
     *
     * <p>빈을 만드는 자리에서 곧장 {@code build()} 하지 않고 빌더를 한 번 거친다. 테스트가 같은 설정 위에
     * {@code MockRestServiceServer} 를 물려, 설정을 베껴 쓰지 않고 실제 설정으로 확인할 수 있어야 하기 때문이다.
     */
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
