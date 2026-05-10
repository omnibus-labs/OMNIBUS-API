package umonaz.omnibus.auth.domain.nice;

import java.io.Serializable;
import java.util.Collection;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import umonaz.omnibus.auth.domain.AuthenticationToken;

@Getter
public final class NiceAuthenticationToken extends AbstractAuthenticationToken
        implements AuthenticationToken<UUID>, Serializable {

    private final UUID userId;

    private final String refreshToken;

    private final String tokenVersionId;

    private final String encData;

    private final String integrityValue;

    @Builder
    public NiceAuthenticationToken(
            final Collection<? extends GrantedAuthority> authorities,
            UUID userId,
            String refreshToken,
            String tokenVersionId,
            String encData,
            String integrityValue) {
        super(authorities);
        setAuthenticated(true);
        this.userId = userId;
        this.refreshToken = refreshToken;
        this.tokenVersionId = tokenVersionId;
        this.encData = encData;
        this.integrityValue = integrityValue;
    }

    public NiceAuthenticationToken(
            final Collection<? extends GrantedAuthority> authorities, UUID userId, String refreshToken) {
        super(authorities);
        setAuthenticated(true);
        this.userId = userId;
        this.refreshToken = refreshToken;
        this.tokenVersionId = null;
        this.encData = null;
        this.integrityValue = null;
    }

    public NiceAuthenticationToken(String tokenVersionId, String encData, String integrityValue) {
        super(null);
        this.userId = null;
        this.refreshToken = null;
        setAuthenticated(false);
        this.tokenVersionId = tokenVersionId;
        this.encData = encData;
        this.integrityValue = integrityValue;
    }

    public static NiceAuthenticationToken of(
            final Collection<? extends GrantedAuthority> authorities,
            final NiceAuthenticationToken niceAuthenticationToken,
            final String refreshToken,
            final UUID userId) {
        return NiceAuthenticationToken.builder()
                .userId(userId)
                .refreshToken(refreshToken)
                .tokenVersionId(niceAuthenticationToken.getTokenVersionId())
                .encData(niceAuthenticationToken.getEncData())
                .integrityValue(niceAuthenticationToken.getIntegrityValue())
                .build();
    }

    public static NiceAuthenticationToken of(
            final String tokenVersionId, final String encData, final String integrityValue) {
        return new NiceAuthenticationToken(tokenVersionId, encData, integrityValue);
    }

    public static NiceAuthenticationToken of(
            final Collection<? extends GrantedAuthority> authorities, UUID userId, final String refreshToken) {
        return new NiceAuthenticationToken(authorities, userId, refreshToken);
    }

    @Override
    public Object getPrincipal() {
        return this.userId.toString();
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getDetails() {
        return this.refreshToken;
    }
}
