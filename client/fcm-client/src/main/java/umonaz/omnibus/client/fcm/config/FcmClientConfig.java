package umonaz.omnibus.client.fcm.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import umonaz.omnibus.client.fcm.FcmCredentials;
import umonaz.omnibus.client.fcm.FcmProperties;

/**
 * FCM 발송 전용 {@code RestClient} 와 자격증명.
 *
 * <p>공용 클라이언트에 얹지 않는 것은 타임아웃 때문이다. 카카오·AdMob 클라이언트와 같은 이유·같은 모양이다.
 */
@Configuration
@EnableConfigurationProperties(FcmProperties.class)
public class FcmClientConfig {

    public static final String REST_CLIENT_BEAN_NAME = "fcmRestClient";

    @Bean(REST_CLIENT_BEAN_NAME)
    RestClient fcmRestClient(final RestClient.Builder restClientBuilder, final FcmProperties fcmProperties) {
        return configure(restClientBuilder, fcmProperties).build();
    }

    @Bean
    FcmCredentials fcmCredentials(final FcmProperties fcmProperties) {
        return new FcmCredentials(fcmProperties);
    }

    /**
     * 주소와 타임아웃을 얹은 빌더를 준다.
     *
     * <p>테스트가 같은 설정 위에 {@code MockRestServiceServer} 를 물려, 설정을 베껴 쓰지 않고 실제 설정으로 확인할 수 있게
     * 빌더를 한 번 거친다.
     */
    public static RestClient.Builder configure(
            final RestClient.Builder restClientBuilder, final FcmProperties fcmProperties) {
        final ClientHttpRequestFactorySettings settings = ClientHttpRequestFactorySettings.defaults()
                .withConnectTimeout(fcmProperties.connectTimeout())
                .withReadTimeout(fcmProperties.readTimeout());

        return restClientBuilder
                .baseUrl(fcmProperties.baseUrl())
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(settings));
    }
}
