package umonaz.omnibus.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.RefreshTokenProvider;
import umonaz.omnibus.auth.domain.Token;
import umonaz.omnibus.auth.domain.nice.NiceAuthenticationToken;
import umonaz.omnibus.auth.exception.AuthSessionExpiredException;
import umonaz.omnibus.auth.exception.AuthTokenNotFoundException;
import umonaz.omnibus.auth.port.TokenDeleter;
import umonaz.omnibus.auth.port.TokenLoader;
import umonaz.omnibus.auth.port.TokenSaver;
import umonaz.omnibus.device.port.out.DeviceTokenDeleter;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.LastLoginRecorder;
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
    private final LastLoginRecorder lastLoginRecorder;
    private final DeviceTokenDeleter deviceTokenDeleter;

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

        lastLoginRecorder.record(uuidUserId, LocalDateTime.now());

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

        final String newRefreshToken = RefreshTokenProvider.generate();

        NiceAuthenticationToken authentication = (NiceAuthenticationToken) securityContext.getAuthentication();

        authentication.setDetails(newRefreshToken);

        securityContext.setAuthentication(authentication);

        securityContextRepository.saveContext(securityContext, request, response);

        return tokenSaver.execute(tokenBuilder
                .id(optionalToken.get().getId())
                .refreshToken(newRefreshToken)
                .build());
    }

    @Transactional
    public Token reissueToken(
            final String refreshToken, final HttpServletRequest request, final HttpServletResponse response) {
        final Optional<Token> token = tokenLoader.loadByRefreshToken(refreshToken);

        if (token.isEmpty()) {
            throw new AuthTokenNotFoundException();
        }

        Users userDetail = userLoader.loadById(token.get().getUserId());

        final String rotatedRefreshToken = RefreshTokenProvider.generate();

        SecurityContext emptySecurityContext = SecurityContextHolder.createEmptyContext();

        NiceAuthenticationToken authenticationToken = NiceAuthenticationToken.of(
                userDetail.getRole().getAuthorities(), userDetail.getId(), rotatedRefreshToken);

        emptySecurityContext.setAuthentication(authenticationToken);

        securityContextRepository.saveContext(emptySecurityContext, request, response);

        final Token newToken = Token.builder()
                .id(token.get().getId())
                .userId(userDetail.getId())
                .refreshToken(rotatedRefreshToken)
                .sessionId(request.getSession(false).getId())
                .build();

        lastLoginRecorder.record(userDetail.getId(), LocalDateTime.now());

        return tokenSaver.execute(newToken);
    }

    public void logout(final UUID userId) {
        tokenLoader.loadByUserId(userId).ifPresent(token -> tokenDeleter.deleteById(token.getId()));
        deviceTokenDeleter.deleteAllByUserId(userId);
    }
}
