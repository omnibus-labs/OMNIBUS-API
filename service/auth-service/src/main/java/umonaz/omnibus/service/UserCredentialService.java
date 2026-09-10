package umonaz.omnibus.service;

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

        // 로그인 성공 시점의 접속 기록. 전단지 부착 배치가 12시간 미접속을 판단하는 유일한 기준이다.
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

    /**
     * 세션 재발급.
     *
     * <p>리프레시 토큰을 매번 새 값으로 교체한다(회전). 앞서는 받은 토큰을 그대로 다시 저장해서, 한 번 새어 나간 토큰이 Redis TTL 30일 내내 유효했다.
     * 회전하면 유출된 토큰은 정당한 사용자가 다음에 재발급하는 순간 저장소에서 사라져 못 쓰게 된다.
     */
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

        // 자동 로그인·앱 기동 시 세션 확인이 모두 이 경로를 탄다. 접속으로 보고 시각을 갱신한다.
        // 갱신 쿼리가 영속성 컨텍스트를 비우므로 userDetail 을 다 쓴 뒤에 부른다.
        lastLoginRecorder.record(userDetail.getId(), LocalDateTime.now());

        return tokenSaver.execute(newToken);
    }

    /**
     * 로그아웃 — 사용자의 refresh token 을 Redis 에서 삭제한다.
     *
     * <p>Token 은 userId 당 1건이므로 이 삭제가 곧 전 기기 로그아웃이다. 이미 토큰이 없으면 조용히 통과한다(멱등).
     * HTTP 세션 무효화는 요청 컨텍스트를 가진 컨트롤러에서 수행한다.
     *
     * <p>기기 FCM 토큰도 함께 지운다. 전 기기에서 내보냈는데 토큰이 남으면 로그아웃한 기기의 잠금화면에 이 계정의 알림이
     * 계속 뜬다. refresh token 이 이미 없어도 지운다 — 기기 토큰의 수명은 refresh token 과 따로 간다.
     */
    public void logout(final UUID userId) {
        tokenLoader.loadByUserId(userId).ifPresent(token -> tokenDeleter.deleteById(token.getId()));
        deviceTokenDeleter.deleteAllByUserId(userId);
    }
}
