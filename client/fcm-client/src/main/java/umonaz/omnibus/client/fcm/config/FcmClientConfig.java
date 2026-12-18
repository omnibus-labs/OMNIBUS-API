package umonaz.omnibus.client.fcm.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import umonaz.omnibus.client.fcm.FcmCredentials;
import umonaz.omnibus.client.fcm.FcmProperties;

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
