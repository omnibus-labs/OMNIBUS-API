package umonaz.omnibus;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * 리프레시 토큰 발급.
 *
 * <p>이 토큰은 서명을 검증하지 않는다. 재발급은 {@code UserCredentialService.reissueToken} 이 Redis 에 저장된 값과
 * 대조해서 판정하고, 그것이 유일한 판정이다. 저장소 조회가 진실이라면 토큰이 스스로 증명할 것은 없으므로 필요한 성질은 하나뿐이다 — 추측할 수 없을 것.
 *
 * <p>그래서 서명 대신 난수를 쓴다. 앞서 있던 JWT 구현은 발급할 때마다 새 키 쌍을 만들고 개인키를 버려서 서명이 원리상 검증될 수 없었다. 검증하지 않는
 * 서명은 토큰에 아무 보장도 더하지 못하면서 발급마다 ES256 키 생성 비용만 냈다.
 *
 * <p>서버가 토큰만 보고 사용자를 알아내야 할 일이 생기면 그때 서명을 붙인다. 그 시점에 필요한 것은 고정 키를 설정에서 주입하는 일이지, 발급마다 키를 새로
 * 만드는 일이 아니다.
 */
public final class RefreshTokenProvider {

    /** 토큰 바이트 길이. 256비트면 저장소 대조 방식에서 추측 시도는 의미가 없다. */
    private static final int TOKEN_BYTES = 32;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();

    private RefreshTokenProvider() {}

    /** 추측할 수 없는 리프레시 토큰 한 개를 만든다. URL 안전 문자만 쓴다. */
    public static String generate() {
        final byte[] token = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(token);
        return ENCODER.encodeToString(token);
    }
}
