package umonaz.omnibus.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.auth.domain.Token;

@Builder
@RequiredArgsConstructor
@Getter
public final class TokenResponse {

    private final String refreshToken;

    @JsonProperty( value = "X-Auth-Token")
    private final String xAuthToken;

    @JsonProperty("X-Auth-Token")
    public String getXAuthToken() {
        return xAuthToken;
    }

    public static TokenResponse of( final Token token ){
        return TokenResponse.builder()
                            .refreshToken( token.getRefreshToken() )
                            .xAuthToken( token.getSessionId() )
                            .build();
    }
}
