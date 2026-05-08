package umonaz.omnibus.auth.domain;

import lombok.Builder;
import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import umonaz.omnibus.users.domain.model.entity.Users;
import java.util.UUID;

@Getter
public final class NiceAuthenticationToken extends AbstractAuthenticationToken {

    private final UUID userId;

    private final String refreshToken;

    private final String tokenVersionId;

    private final String encData;

    private final String integrityValue;

    @Builder
    public NiceAuthenticationToken(
            Users user,
            String refreshToken,
            String tokenVersionId,
            String encData,
            String integrityValue
    ) {
        super(user.getAuthorities());
        setAuthenticated(true);
        this.userId = user.getId();
        this.refreshToken = refreshToken;
        this.tokenVersionId = tokenVersionId;
        this.encData = encData;
        this.integrityValue = integrityValue;
    }

    public NiceAuthenticationToken(
            Users user,
            String refreshToken
    ) {
        super(user.getAuthorities());
        setAuthenticated(true);
        this.userId = user.getId();
        this.refreshToken = refreshToken;
        this.tokenVersionId = null;
        this.encData = null;
        this.integrityValue = null;
    }

    public NiceAuthenticationToken(
            String tokenVersionId,
            String encData,
            String integrityValue
    ) {
        super(null);
        this.userId = null;
        this.refreshToken = null;
        setAuthenticated(false);
        this.tokenVersionId = tokenVersionId;
        this.encData = encData;
        this.integrityValue = integrityValue;
    }

    public static NiceAuthenticationToken of( final NiceAuthenticationToken niceAuthenticationToken, final String refreshToken, final Users user ){
        return NiceAuthenticationToken.builder()
                .user( user )
                .refreshToken( refreshToken )
                .tokenVersionId( niceAuthenticationToken.getTokenVersionId() )
                .encData( niceAuthenticationToken.getEncData() )
                .integrityValue( niceAuthenticationToken.getIntegrityValue() )
                .build();
    }

    public static NiceAuthenticationToken of( final String tokenVersionId, final String encData, final String integrityValue ){
        return new NiceAuthenticationToken(tokenVersionId, encData, integrityValue);
    }

    public static NiceAuthenticationToken of( final Users users, final String refreshToken ){
        return new NiceAuthenticationToken(users, refreshToken);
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
