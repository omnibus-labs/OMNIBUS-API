package umonaz.omnibus.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.JwtProvider;
import umonaz.omnibus.auth.domain.Token;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.auth.exception.AuthSessionExpiredException;
import umonaz.omnibus.auth.exception.AuthTokenNotFoundException;
import umonaz.omnibus.auth.port.TokenDeleter;
import umonaz.omnibus.auth.port.TokenLoader;
import umonaz.omnibus.auth.port.TokenSaver;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserCredentialService {

    // data-jpa -> userJpaLoader
    private final UserLoader userLoader;
    private final TokenLoader tokenLoader;
    private final TokenSaver tokenSaver;
    private final TokenDeleter tokenDeleter;
    private final SecurityContextRepository securityContextRepository;

    @Transactional
    public Token issueToken(
            final String userId,
            final String refreshToken,
            final HttpServletRequest request,
            final HttpServletResponse response) {

        final SecurityContext securityContext = SecurityContextHolder.getContext();

        if (Objects.isNull(securityContext) || Objects.isNull(securityContext.getAuthentication())) {
            throw new AuthSessionExpiredException();
        }

        final UUID uuidUserId = UUID.fromString(userId);

        final Optional<Token> optionalToken = tokenLoader.loadByUserId(uuidUserId);

        final Token.TokenBuilder tokenBuilder = Token.builder()
                .userId(uuidUserId)
                .sessionId(request.getSession(false).getId());

        if (optionalToken.isEmpty()) {
            return tokenSaver.execute(tokenBuilder
                    .id(UUID.randomUUID())
                    .refreshToken(refreshToken)
                    .build());
        }

        final String newRefreshToken = JwtProvider.generateRefreshToken(uuidUserId);

        NiceAuthenticationToken authentication = (NiceAuthenticationToken) securityContext.getAuthentication();

        authentication.setDetails(newRefreshToken);

        securityContext.setAuthentication(authentication);

        securityContextRepository.saveContext(securityContext, request, response);

        return tokenSaver.execute(tokenBuilder
                .id(optionalToken.get().getId())
                .refreshToken(newRefreshToken)
                .build());
    }

    @Transactional(readOnly = true)
    public Token reissueToken(
            final String refreshToken, final HttpServletRequest request, final HttpServletResponse response) {
        final Optional<Token> token = tokenLoader.loadByRefreshToken(refreshToken);

        if (token.isEmpty()) {
            throw new AuthTokenNotFoundException();
        }

        Users userDetail = userLoader.loadById(token.get().getUserId());

        SecurityContext emptySecurityContext = SecurityContextHolder.createEmptyContext();

        NiceAuthenticationToken authenticationToken = NiceAuthenticationToken.of(
                userDetail.getRole().getAuthorities(),
                userDetail.getId(),
                token.get().getRefreshToken());

        emptySecurityContext.setAuthentication(authenticationToken);

        securityContextRepository.saveContext(emptySecurityContext, request, response);

        final Token newToken = Token.builder()
                .id(token.get().getId())
                .userId(userDetail.getId())
                .refreshToken(refreshToken)
                .sessionId(request.getSession(false).getId())
                .build();

        return tokenSaver.execute(newToken);
    }

    /**
     * 로그아웃 — 사용자의 refresh token 을 Redis 에서 삭제한다.
     *
     * <p>Token 은 userId 당 1건이므로 이 삭제가 곧 전 기기 로그아웃이다. 이미 토큰이 없으면 조용히 통과한다(멱등).
     * HTTP 세션 무효화는 요청 컨텍스트를 가진 컨트롤러에서 수행한다.
     */
    public void logout(final UUID userId) {
        tokenLoader.loadByUserId(userId).ifPresent(token -> tokenDeleter.deleteById(token.getId()));
    }
}
