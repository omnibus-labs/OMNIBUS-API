package umonaz.omnibus.client.fcm;

import com.google.auth.oauth2.ServiceAccountCredentials;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

@Slf4j
public class FcmCredentials {

    private static final String MESSAGING_SCOPE = "https://www.googleapis.com/auth/firebase.messaging";

    private final ServiceAccountCredentials serviceAccount;

    public FcmCredentials(final FcmProperties fcmProperties) {
        this.serviceAccount = load(fcmProperties.credentials());
        if (Objects.isNull(serviceAccount)) {
            log.warn("[Fcm] omnibus.fcm.credentials 가 비어 있어 푸시를 보내지 않습니다.");
        }
    }

    public boolean isEnabled() {
        return Objects.nonNull(serviceAccount);
    }

    public String projectId() {
        return serviceAccount.getProjectId();
    }

    public String accessToken() {
        try {
            serviceAccount.refreshIfExpired();
            return serviceAccount.getAccessToken().getTokenValue();
        } catch (final IOException e) {
            throw new IllegalStateException(
                    "fcm access token refresh failed: " + e.getClass().getSimpleName());
        }
    }

    private static ServiceAccountCredentials load(final String encoded) {
        if (!StringUtils.hasText(encoded)) {
            return null;
        }
        try {
            final byte[] json = Base64.getDecoder().decode(encoded.strip());
            return (ServiceAccountCredentials) ServiceAccountCredentials.fromStream(new ByteArrayInputStream(json))
                    .createScoped(MESSAGING_SCOPE);
        } catch (final IllegalArgumentException | IOException | ClassCastException e) {
            throw new IllegalStateException("omnibus.fcm.credentials 를 서비스 계정 JSON(base64)으로 읽지 못했습니다. cause="
                    + e.getClass().getSimpleName());
        }
    }
}
