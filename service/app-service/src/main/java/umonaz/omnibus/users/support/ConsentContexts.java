package umonaz.omnibus.users.support;

import jakarta.servlet.http.HttpServletRequest;
import umonaz.omnibus.consent.domain.model.entity.ConsentContext;

public final class ConsentContexts {

    private ConsentContexts() {}

    public static ConsentContext from(final HttpServletRequest request) {
        if (request == null) {
            return ConsentContext.empty();
        }
        return new ConsentContext(request.getRemoteAddr(), request.getHeader("User-Agent"));
    }
}
