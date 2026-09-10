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

/**
 * FCM HTTP v1 로 기기 한 대에 알림을 보낸다.
 *
 * <p>Firebase Admin SDK 를 쓰지 않는다. 필요한 것은 POST 한 번과 OAuth 토큰뿐인데 Admin SDK 는 Firestore·Storage·
 * gRPC 까지 끌고 온다. 토큰 발급만 google-auth 에 맡기고({@link FcmCredentials}) 발송은 다른 외부 클라이언트와 같은
 * {@code RestClient} 로 부른다. 덕분에 {@code MockRestServiceServer} 로 요청 모양과 오류 분류를 그대로 검증한다.
 *
 * <p>재시도하지 않는다. 푸시는 「되면 좋은」 채널이고 알림의 원본은 앱 안의 알림함이다. 보내지 못한 알림도 앱을 열면
 * 알림함에 그대로 있다.
 */
@Component
@Slf4j
public class FcmClient {

    /** 안드로이드 알림 채널. 앱이 같은 id 로 채널을 만들어 두어야 사용자 설정(소리·진동)이 그 채널에 붙는다. */
    public static final String ANDROID_CHANNEL_ID = "omnibus_push";

    /**
     * 기기가 꺼져 있을 때 FCM 이 들고 있을 시간. 기본값은 4주다.
     *
     * <p>「새 포스트잇」이 몇 주 뒤에 뜨면 무엇에 대한 알림인지 알 수 없다. 하루가 지난 알림은 알림함에서 보는 편이 낫다.
     */
    private static final String ANDROID_TTL = "86400s";

    /**
     * 「이 토큰은 끝났다」로 읽는 오류 코드.
     *
     * <p>{@code UNREGISTERED} 는 앱 삭제·토큰 교체, {@code SENDER_ID_MISMATCH} 는 다른 Firebase 프로젝트의 토큰(dev
     * 빌드의 토큰이 prod 서버에 올라온 경우)이다. {@code INVALID_ARGUMENT} 는 payload 가 잘못돼도 오는 코드지만 Firebase
     * 가이드가 토큰 삭제 대상으로 꼽고, 이 서버의 payload 는 고정된 모양이라(테스트로 묶었다) 남는 원인은 토큰뿐이다.
     *
     * <p>나머지(할당량·일시 장애·APNs 인증서 문제)는 토큰이 멀쩡하다. 여기에 넣으면 장애 한 번에 사용자 토큰이 쓸려 나가
     * 그 사람들에게 다시는 알림이 가지 않는다.
     */
    private static final Set<String> INVALID_TOKEN_ERROR_CODES =
            Set.of("UNREGISTERED", "SENDER_ID_MISMATCH", "INVALID_ARGUMENT");

    /** 로그에 남기는 토큰 앞자리 수. 어느 기기인지 가려낼 만큼만 남긴다. */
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

    /** 자격증명이 설정된 환경인지. 꺼져 있으면 {@link #send} 가 FCM 을 부르지 않는다. */
    public boolean isEnabled() {
        return fcmCredentials.isEnabled();
    }

    /** 기기 한 대에 보낸다. 예외를 던지지 않고 결과로만 알린다 — 여러 기기에 이어 보내는 도중 한 대의 실패가 나머지를 막지 않게. */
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
            // 타임아웃·DNS·액세스 토큰 발급 실패. 메시지에 무엇이 실릴지 보증할 수 없어 클래스 이름만 남긴다.
            log.warn(
                    "[Fcm] 발송에 실패했습니다. token={} cause={}",
                    mask(deviceToken),
                    e.getClass().getSimpleName());
            return FcmSendResult.FAILED;
        }
    }

    /** 토큰의 앞 몇 자만 남긴다. 토큰을 가진 사람은 그 기기로 푸시를 보낼 수 있어 로그에 통째로 남기지 않는다. */
    static String mask(final String deviceToken) {
        return deviceToken.substring(0, Math.min(MASKED_TOKEN_LENGTH, deviceToken.length())) + "…";
    }

    private static Map<String, Object> payload(final String deviceToken, final FcmMessage message) {
        return Map.of(
                "token", deviceToken,
                "notification", Map.of("title", message.title(), "body", message.body()),
                "data", message.data(),
                // 백그라운드·종료 상태의 안드로이드는 HIGH 여야 도즈 모드를 깨고 곧바로 트레이에 뜬다.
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

    /**
     * FCM 오류 본문에서 오류 코드를 꺼낸다.
     *
     * <p>v1 은 gRPC 상태({@code error.status})와 FCM 고유 코드({@code error.details[].errorCode})를 함께 준다. 토큰의
     * 생사는 고유 코드가 가르므로 그쪽을 먼저 보고, 없으면 상태를 쓴다. 본문을 읽을 수 없으면 {@code null} 이다 — 모르는
     * 오류로 토큰을 지우지 않는다.
     */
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
