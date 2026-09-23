package umonaz.omnibus.client.fcm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import umonaz.omnibus.client.fcm.config.FcmClientConfig;

/**
 * FCM HTTP v1 로 무엇이 나가고, FCM 의 답을 어떻게 가르는지 고정한다.
 *
 * <p>가르는 쪽이 더 중요하다. 「이 토큰은 끝났다」를 놓치면 죽은 토큰에 영원히 보내고, 일시 장애를 「끝났다」로 읽으면 멀쩡한
 * 사용자의 토큰을 지워 그 사람에게 다시는 알림이 가지 않는다.
 */
@DisplayName("FcmClient")
class FcmClientTest {

    private static final String PROJECT_ID = "aunai-dev";
    private static final String DEVICE_TOKEN = "dGVzdC10b2tlbg:APA91bH-sample";
    private static final String SEND_URL = "https://fcm.googleapis.com/v1/projects/aunai-dev/messages:send";

    private MockRestServiceServer server;
    private FcmCredentials fcmCredentials;
    private FcmClient fcmClient;

    @BeforeEach
    void setUp() {
        fcmCredentials = mock(FcmCredentials.class);
        given(fcmCredentials.isEnabled()).willReturn(true);
        given(fcmCredentials.projectId()).willReturn(PROJECT_ID);
        given(fcmCredentials.accessToken()).willReturn("access-token");

        // 실제 빈 설정을 그대로 쓴 뒤 요청 팩토리만 목으로 바꾼다. 설정을 베껴 쓰면 주소 검증이 테스트 자신을 확인하게 된다.
        final RestClient.Builder builder =
                FcmClientConfig.configure(RestClient.builder(), new FcmProperties(null, null, null, null));
        server = MockRestServiceServer.bindTo(builder).build();
        fcmClient = new FcmClient(builder.build(), fcmCredentials);
    }

    @Test
    @DisplayName("서비스 계정 액세스 토큰을 달고 프로젝트의 messages:send 로 보낸다")
    void 요청_모양() {
        server.expect(requestTo(SEND_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer access-token"))
                .andExpect(jsonPath("$.message.token").value(DEVICE_TOKEN))
                .andExpect(jsonPath("$.message.notification.title").value("새 포스트잇"))
                .andExpect(jsonPath("$.message.notification.body").value("누군가 내 문에 포스트잇을 붙였어요"))
                .andExpect(jsonPath("$.message.data.type").value("NEW_POSTIT"))
                .andRespond(withSuccess("{\"name\":\"projects/aunai-dev/messages/1\"}", MediaType.APPLICATION_JSON));

        assertThat(fcmClient.send(DEVICE_TOKEN, message())).isEqualTo(FcmSendResult.SENT);
        server.verify();
    }

    @Test
    @DisplayName("백그라운드·종료 상태에서도 트레이에 뜨도록 우선순위·채널·사운드를 싣고, 하루가 지난 알림은 버리게 한다")
    void 플랫폼_설정() {
        server.expect(requestTo(SEND_URL))
                .andExpect(jsonPath("$.message.android.priority").value("HIGH"))
                .andExpect(jsonPath("$.message.android.ttl").value("86400s"))
                .andExpect(jsonPath("$.message.android.notification.channel_id").value("omnibus_push"))
                .andExpect(jsonPath("$.message.apns.payload.aps.sound").value("default"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        fcmClient.send(DEVICE_TOKEN, message());

        server.verify();
    }

    @ParameterizedTest(name = "{0} {2} → 토큰을 지운다")
    @CsvSource({
        "404, NOT_FOUND, UNREGISTERED",
        "400, INVALID_ARGUMENT, INVALID_ARGUMENT",
        "403, PERMISSION_DENIED, SENDER_ID_MISMATCH"
    })
    @DisplayName("FCM 이 토큰을 더는 쓸 수 없다고 답하면 무효 토큰으로 돌려준다")
    void 무효_토큰(final int status, final String grpcStatus, final String errorCode) {
        respondError(status, grpcStatus, errorCode);

        assertThat(fcmClient.send(DEVICE_TOKEN, message())).isEqualTo(FcmSendResult.INVALID_TOKEN);
    }

    @ParameterizedTest(name = "{0} {2} → 토큰을 남긴다")
    @CsvSource({
        "503, UNAVAILABLE, UNAVAILABLE",
        "500, INTERNAL, INTERNAL",
        "429, RESOURCE_EXHAUSTED, QUOTA_EXCEEDED",
        "401, UNAUTHENTICATED, THIRD_PARTY_AUTH_ERROR"
    })
    @DisplayName("일시 장애·우리 쪽 인증 문제는 실패로만 돌려준다 — 멀쩡한 사용자의 토큰을 지우면 다시는 알림이 가지 않는다")
    void 일시_실패(final int status, final String grpcStatus, final String errorCode) {
        respondError(status, grpcStatus, errorCode);

        assertThat(fcmClient.send(DEVICE_TOKEN, message())).isEqualTo(FcmSendResult.FAILED);
    }

    @Test
    @DisplayName("오류 본문을 읽을 수 없으면 실패로만 본다")
    void 알수없는_오류본문() {
        server.expect(requestTo(SEND_URL))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY).body("<html>bad gateway</html>"));

        assertThat(fcmClient.send(DEVICE_TOKEN, message())).isEqualTo(FcmSendResult.FAILED);
    }

    @Test
    @DisplayName("액세스 토큰을 받지 못하면 보내지 않고 실패로 돌려준다")
    void 액세스토큰_실패() {
        given(fcmCredentials.accessToken()).willThrow(new IllegalStateException("oauth down"));

        assertThat(fcmClient.send(DEVICE_TOKEN, message())).isEqualTo(FcmSendResult.FAILED);
        server.verify();
    }

    @Test
    @DisplayName("자격증명이 설정되지 않은 환경에서는 FCM 을 부르지 않는다 — 로컬·테스트는 Firebase 없이 돈다")
    void 비활성() {
        given(fcmCredentials.isEnabled()).willReturn(false);

        assertThat(fcmClient.isEnabled()).isFalse();
        assertThat(fcmClient.send(DEVICE_TOKEN, message())).isEqualTo(FcmSendResult.FAILED);
        server.verify();
    }

    @Test
    @DisplayName("로그에는 토큰의 앞 8자만 남긴다 — 토큰을 가진 사람은 그 기기로 푸시를 보낼 수 있다")
    void 토큰_가림() {
        assertThat(FcmClient.mask(DEVICE_TOKEN)).isEqualTo("dGVzdC10…").doesNotContain("APA91bH");
        assertThat(FcmClient.mask("short")).isEqualTo("short…");
    }

    private void respondError(final int status, final String grpcStatus, final String errorCode) {
        server.expect(requestTo(SEND_URL))
                .andRespond(withStatus(HttpStatus.valueOf(status))
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(
                                """
                                {"error":{"code":%d,"message":"fcm error","status":"%s","details":[
                                  {"@type":"type.googleapis.com/google.firebase.fcm.v1.FcmError","errorCode":"%s"}]}}
                                """
                                        .formatted(status, grpcStatus, errorCode)));
    }

    private static FcmMessage message() {
        return new FcmMessage("새 포스트잇", "누군가 내 문에 포스트잇을 붙였어요", Map.of("type", "NEW_POSTIT"));
    }
}
