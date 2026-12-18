package umonaz.omnibus;

import java.security.SecureRandom;
import java.util.Base64;

public final class RefreshTokenProvider {

    private static final int TOKEN_BYTES = 32;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();

    private RefreshTokenProvider() {}

    public static String generate() {
        final byte[] token = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(token);
        return ENCODER.encodeToString(token);
    }
}
