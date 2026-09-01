package umonaz.omnibus;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("RefreshTokenProvider — 리프레시 토큰 발급")
class RefreshTokenProviderTest {

    /**
     * 이 토큰의 유일한 보안 성질은 「추측할 수 없다」이다.
     *
     * <p>서명을 검증하지 않고 Redis 대조로만 판정하므로, 값이 겹치거나 예측 가능해지면 그 자리에서 남의 세션을 재발급받을 수 있게 된다.
     */
    @Test
    @DisplayName("발급할 때마다 다른 값이 나온다")
    void generatesDistinctTokens() {
        final Set<String> tokens = new HashSet<>();
        for (int i = 0; i < 1_000; i++) {
            tokens.add(RefreshTokenProvider.generate());
        }

        assertThat(tokens).hasSize(1_000);
    }

    @Test
    @DisplayName("URL 안전 문자만 쓴다 — 본문·헤더 어디에 실려도 그대로 왕복한다")
    void generatesUrlSafeToken() {
        assertThat(RefreshTokenProvider.generate()).matches("^[A-Za-z0-9_-]+$");
    }

    @Test
    @DisplayName("256비트를 패딩 없이 인코딩한 43자다")
    void generatesTokenOf256Bits() {
        assertThat(RefreshTokenProvider.generate()).hasSize(43);
    }
}
