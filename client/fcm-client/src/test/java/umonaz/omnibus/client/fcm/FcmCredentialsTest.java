package umonaz.omnibus.client.fcm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("FcmCredentials — 서비스 계정 자격증명")
class FcmCredentialsTest {

    @Test
    @DisplayName("자격증명이 비어 있으면 발송을 끈다 — 로컬·테스트 환경은 Firebase 없이 뜬다")
    void 비어있으면_비활성() {
        assertThat(new FcmCredentials(properties(null)).isEnabled()).isFalse();
        assertThat(new FcmCredentials(properties(" ")).isEnabled()).isFalse();
    }

    @Test
    @DisplayName("값이 있는데 읽을 수 없으면 기동을 멈춘다 — 잘못 넣은 키로 조용히 푸시가 끊기면 아무도 모른다")
    void 잘못된값_기동중단() {
        assertThatThrownBy(() -> new FcmCredentials(properties("not-base64-json!!")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageNotContaining("not-base64-json");
    }

    @Test
    @DisplayName("base64 로 넣은 서비스 계정 JSON 에서 프로젝트를 읽는다 — dev·prod 가 키만 바꿔 끼운다")
    void 서비스계정_읽기() throws Exception {
        FcmCredentials credentials = new FcmCredentials(properties(serviceAccount("aunai-dev")));

        assertThat(credentials.isEnabled()).isTrue();
        assertThat(credentials.projectId()).isEqualTo("aunai-dev");
    }

    private static FcmProperties properties(final String credentials) {
        return new FcmProperties(credentials, null, null, null);
    }

    /** 실제 형식을 갖춘 서비스 계정 JSON. 개인키는 매번 새로 만든 것이라 어디에도 쓸 수 없다. */
    static String serviceAccount(final String projectId) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        String privateKey = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII))
                        .encodeToString(generator.generateKeyPair().getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----\n";
        String json = new ObjectMapper()
                .writeValueAsString(Map.of(
                        "type", "service_account",
                        "project_id", projectId,
                        "private_key_id", "test-key-id",
                        "private_key", privateKey,
                        "client_email", "push@" + projectId + ".iam.gserviceaccount.com",
                        "client_id", "1234567890",
                        "token_uri", "https://oauth2.googleapis.com/token"));
        return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }
}
