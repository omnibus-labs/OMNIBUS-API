package umonaz.omnibus.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import umonaz.omnibus.auth.domain.NiceAuthenticationToken;

import java.io.IOException;

public class NiceAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

    private final SecurityContextRepository securityContextRepository;

    public NiceAuthenticationFilter(SecurityContextRepository securityContextRepository, AuthenticationManager authenticationManager) {
        super(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET,"/account/verified/sign-up/nice"));
        this.securityContextRepository = securityContextRepository;
        setAuthenticationManager( authenticationManager );
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws
            AuthenticationException,
            IOException,
            ServletException {
        String tokenVersionId  = request.getParameter("token_version_id");
        String encData         = request.getParameter("enc_data");
        String integrityValue  = request.getParameter("integrity_value");

        NiceAuthenticationToken token = new NiceAuthenticationToken(tokenVersionId, encData, integrityValue);

        return getAuthenticationManager().authenticate(token);
    }

    @Override
    protected void successfulAuthentication(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain,
            Authentication authResult
    ) throws IOException, ServletException {

        NiceAuthenticationToken niceAuthenticationToken = (NiceAuthenticationToken) authResult;

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication( niceAuthenticationToken );

        securityContextRepository.saveContext(context, request, response);
        SecurityContextHolder.setContext(context);

        response.sendRedirect("/api/auth/token");
    }
}
