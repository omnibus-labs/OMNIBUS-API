package umonaz.omnibus.api.users.support;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import umonaz.omnibus.consent.domain.model.entity.ConsentContext;

/**
 * 동의 증적의 IP 가 위조되지 않는지 검증한다.
 *
 * <p>nginx 는 {@code $proxy_add_x_forwarded_for} 로 클라이언트가 보낸 XFF 뒤에 실제 IP 를 덧붙인다.
 * 앞서는 그 헤더의 맨 앞 값을 그대로 기록해, 사용자가 자기 동의 기록의 IP 칸을 직접 채울 수 있었다.
 */
@DisplayName("ConsentContexts — 동의 증적 요청 환경 추출")
class ConsentContextsTest {

    @Test
    @DisplayName("클라이언트가 보낸 X-Forwarded-For 를 기록하지 않는다")
    void ignoresForgedForwardedForHeader() {
        final MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.10");
        // 공격자가 앞에 심어 둔 값 + nginx 가 뒤에 덧붙인 실제 IP
        request.addHeader("X-Forwarded-For", "8.8.8.8, 203.0.113.10");

        final ConsentContext context = ConsentContexts.from(request);

        assertThat(context.ipAddress()).isEqualTo("203.0.113.10");
    }

    @Test
    @DisplayName("X-Real-IP·CF-Connecting-IP 도 기록하지 않는다")
    void ignoresOtherForwardedHeaders() {
        final MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.10");
        request.addHeader("X-Real-IP", "1.1.1.1");
        request.addHeader("CF-Connecting-IP", "2.2.2.2");

        assertThat(ConsentContexts.from(request).ipAddress()).isEqualTo("203.0.113.10");
    }

    @Test
    @DisplayName("User-Agent 는 그대로 남긴다")
    void keepsUserAgent() {
        final MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.10");
        request.addHeader("User-Agent", "omnibus-app/1.0");

        assertThat(ConsentContexts.from(request).userAgent()).isEqualTo("omnibus-app/1.0");
    }

    @Test
    @DisplayName("요청이 없으면 빈 증적을 돌려준다")
    void returnsEmptyWithoutRequest() {
        assertThat(ConsentContexts.from(null)).isEqualTo(ConsentContext.empty());
    }
}
