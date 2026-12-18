package umonaz.omnibus.client.fcm;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import umonaz.omnibus.client.fcm.config.FcmClientConfig;

@Component
@Slf4j
public class FcmClient {

    public static final String ANDROID_CHANNEL_ID = "omnibus_push";

    private static final String ANDROID_TTL = "86400s";

    private static final Set<String> INVALID_TOKEN_ERROR_CODES =
            Set.of("UNREGISTERED", "SENDER_ID_MISMATCH", "INVALID_ARGUMENT");

    private static final int MASKED_TOKEN_LENGTH = 8;

    private final RestClient restClient;
    private final FcmCredentials fcmCredentials;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public FcmClient(
            @Qualifier(FcmClientConfig.REST_CLIENT_BEAN_NAME) final RestClient restClient,
            final FcmCredentials fcmCredentials) {
        this.restClient = restClient;
        this.fcmCredentials = fcmCredentials;
    }

    public boolean isEnabled() {
        return fcmCredentials.isEnabled();
    }

    public FcmSendResult send(final String deviceToken, final FcmMessage message) {
        if (!isEnabled()) {
            return FcmSendResult.FAILED;
        }
        try {
            restClient
                    .post()
                    .uri("/v1/projects/{projectId}/messages:send", fcmCredentials.projectId())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + fcmCredentials.accessToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("message", payload(deviceToken, message)))
                    .retrieve()
                    .toBodilessEntity();
            return FcmSendResult.SENT;
        } catch (final HttpStatusCodeException e) {
            final String errorCode = errorCode(e.getResponseBodyAsString());
            if (Objects.nonNull(errorCode) && INVALID_TOKEN_ERROR_CODES.contains(errorCode)) {
                log.info("[Fcm] 더 쓸 수 없는 토큰입니다. token={} errorCode={}", mask(deviceToken), errorCode);
                return FcmSendResult.INVALID_TOKEN;
            }
            log.warn("[Fcm] 발송이 {} 로 실패했습니다. token={} errorCode={}", e.getStatusCode(), mask(deviceToken), errorCode);
            return FcmSendResult.FAILED;
        } catch (final RestClientException | IllegalStateException e) {
            log.warn(
                    "[Fcm] 발송에 실패했습니다. token={} cause={}",
                    mask(deviceToken),
                    e.getClass().getSimpleName());
            return FcmSendResult.FAILED;
        }
    }

    static String mask(final String deviceToken) {
        return deviceToken.substring(0, Math.min(MASKED_TOKEN_LENGTH, deviceToken.length())) + "…";
    }

    private static Map<String, Object> payload(final String deviceToken, final FcmMessage message) {
        return Map.of(
                "token", deviceToken,
                "notification", Map.of("title", message.title(), "body", message.body()),
                "data", message.data(),
                "android",
                        Map.of(
                                "priority",
                                "HIGH",
                                "ttl",
                                ANDROID_TTL,
                                "notification",
                                Map.of("channel_id", ANDROID_CHANNEL_ID)),
                "apns", Map.of("payload", Map.of("aps", Map.of("sound", "default"))));
    }

    private String errorCode(final String body) {
        try {
            final JsonNode error = objectMapper.readTree(body).path("error");
            for (final JsonNode detail : error.path("details")) {
                if (detail.hasNonNull("errorCode")) {
                    return detail.get("errorCode").asText();
                }
            }
            return error.path("status").asText(null);
        } catch (final JsonProcessingException e) {
            return null;
        }
    }
}
