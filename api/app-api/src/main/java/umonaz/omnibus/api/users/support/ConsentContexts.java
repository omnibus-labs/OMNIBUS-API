package umonaz.omnibus.api.users.support;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import umonaz.omnibus.consent.domain.model.entity.ConsentContext;

/** 동의 증적에 남길 요청 환경(IP·User-Agent)을 HTTP 요청에서 추출한다. */
public final class ConsentContexts {

    /** 프록시·로드밸런서를 거치면 remoteAddr 이 내부 IP 가 되므로 전달 헤더를 먼저 본다. */
    private static final List<String> FORWARDED_HEADERS = List.of("X-Forwarded-For", "X-Real-IP", "CF-Connecting-IP");

    private ConsentContexts() {}

    public static ConsentContext from(final HttpServletRequest request) {
        if (request == null) {
            return ConsentContext.empty();
        }
        return new ConsentContext(extractClientIp(request), request.getHeader("User-Agent"));
    }

    private static String extractClientIp(final HttpServletRequest request) {
        for (final String header : FORWARDED_HEADERS) {
            final String value = request.getHeader(header);
            if (value != null && !value.isBlank() && !"unknown".equalsIgnoreCase(value)) {
                // X-Forwarded-For 는 "client, proxy1, proxy2" 형태 — 맨 앞이 원 클라이언트다
                return value.split(",")[0].strip();
            }
        }
        return request.getRemoteAddr();
    }
}
