package umonaz.omnibus.support;

import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import umonaz.omnibus.auth.domain.AuthenticationToken;
import umonaz.omnibus.auth.exception.AuthSessionExpiredException;

@Component
@RequiredArgsConstructor
public class LoginTokenResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(LoginToken.class);
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory)
            throws Exception {
        final SecurityContext securityContext = SecurityContextHolder.getContext();

        if (Objects.isNull(securityContext) || Objects.isNull(securityContext.getAuthentication())) {
            throw new AuthSessionExpiredException();
        }

        return ((AuthenticationToken<?>) securityContext.getAuthentication()).getUserId();
    }
}
