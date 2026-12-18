package umonaz.omnibus;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("RefreshTokenProvider — 리프레시 토큰 발급")
class RefreshTokenProviderTest {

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
