package umonaz.omnibus.support;

import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import umonaz.omnibus.auth.domain.AuthenticationToken;
import umonaz.omnibus.auth.exception.AuthSessionExpiredException;
import umonaz.omnibus.exception.AuthSupportTypeMismatchException;
import umonaz.omnibus.users.port.out.UserLoader;

@Component
@RequiredArgsConstructor
public class LoginUserResolver implements HandlerMethodArgumentResolver {

    private final UserLoader userLoader;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(LoginUser.class);
    }

    @Override
    @Transactional(readOnly = true)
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

        AuthenticationToken<?> authenticationToken = (AuthenticationToken<?>) securityContext.getAuthentication();

        Object getUserId = authenticationToken.getUserId();

        if (getUserId instanceof UUID uuidUserId) {
            return userLoader.loadWithDoorById(uuidUserId);
        }

        throw new AuthSupportTypeMismatchException();
    }
}
