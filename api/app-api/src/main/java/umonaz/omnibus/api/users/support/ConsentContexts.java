package umonaz.omnibus.api.users.support;

import jakarta.servlet.http.HttpServletRequest;
import umonaz.omnibus.consent.domain.model.entity.ConsentContext;

/**
 * 동의 증적에 남길 요청 환경(IP·User-Agent)을 HTTP 요청에서 추출한다.
 *
 * <p>이 값은 분쟁이 났을 때 「누가 언제 어디서 동의했는가」를 답하는 기록이다. 사용자가 직접 채울 수
 * 있으면 증적으로서 값이 없다.
 */
public final class ConsentContexts {

    private ConsentContexts() {}

    /**
     * IP 는 {@code request.getRemoteAddr()} 하나만 본다.
     *
     * <p>앞서는 {@code X-Forwarded-For} → {@code X-Real-IP} → {@code CF-Connecting-IP} 순으로 헤더를 먼저
     * 보고 XFF 의 맨 앞 값을 썼다. 그런데 nginx 는 {@code $proxy_add_x_forwarded_for} 로 <b>클라이언트가
     * 보낸 XFF 뒤에 실제 IP 를 덧붙인다.</b> 즉 {@code X-Forwarded-For: 8.8.8.8} 을 보내면 백엔드가 받는
     * 값은 {@code "8.8.8.8, <진짜 IP>"} 가 되고, 맨 앞을 고르는 코드는 사용자가 적어 넣은 값을 증적에
     * 기록했다.
     *
     * <p>헤더를 직접 파싱하는 대신 서블릿 컨테이너에 맡긴다. Tomcat 의 {@code RemoteIpValve} 는 XFF 를
     * 오른쪽부터 훑어 신뢰 프록시 목록({@code server.tomcat.remoteip.internal-proxies}, 기본값이 사설
     * 대역)에 없는 첫 주소를 고르므로, 클라이언트가 앞에 무엇을 덧붙이든 결과가 바뀌지 않는다.
     *
     * <p><b>배포 전제:</b> {@code server.forward-headers-strategy: NATIVE} 와
     * {@code server.tomcat.remoteip.remote-ip-header: X-Forwarded-For} 가 켜져 있어야 한다. 꺼져 있으면
     * 여기서 nginx 의 주소가 잡힌다 — 틀린 값이지만 <b>위조된 값은 아니다.</b> 위조 가능한 기록보다
     * 명백히 비어 보이는 기록이 낫다.
     */
    public static ConsentContext from(final HttpServletRequest request) {
        if (request == null) {
            return ConsentContext.empty();
        }
        return new ConsentContext(request.getRemoteAddr(), request.getHeader("User-Agent"));
    }
}
