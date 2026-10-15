package umonaz.omnibus.global.security;

import jakarta.servlet.http.HttpServletRequest;

public class RequestSessionHolder {

    public static String extractToken(final HttpServletRequest request) {
        return request.getHeader("X-Auth-Token");
    }
}
