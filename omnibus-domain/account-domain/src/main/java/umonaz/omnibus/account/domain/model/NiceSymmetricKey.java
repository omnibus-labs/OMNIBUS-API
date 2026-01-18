package umonaz.omnibus.account.domain.model;

import java.time.Duration;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import umonaz.omnibus.account.domain.credential.NiceCredentialMaterial;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;
import umonaz.omnibus.client.response.NiceAuthResponseBody;

@Builder
@RedisHash( value = "nice:symmetrickey", timeToLive = 600L )
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class NiceSymmetricKey{

    private final static @Getter Duration ttl = Duration.ofSeconds( 600L );

    private final static String redisHashKey = "nice:symmetrickey";

    @Id
    private String tokenVersionId;

    private NiceSymmetricSalt niceSymmetricSalt;

    public String getId() {
        return redisHashKey.concat(tokenVersionId);
    }
    
    public static NiceSymmetricKey of( NiceAuthResponseBody responseBody, NiceSymmetricSalt niceSymmetricSalt ) {
        return NiceSymmetricKey.builder()
                               .tokenVersionId( responseBody.tokenVersionId() )
                               .niceSymmetricSalt( niceSymmetricSalt )
                               .build();
    }

    public static NiceSymmetricKey of( final NiceCredentialMaterial niceCredentialMaterial ) {
        return NiceSymmetricKey.builder()
                               .tokenVersionId( niceCredentialMaterial.niceAuthResponseBody().tokenVersionId() )
                               .niceSymmetricSalt( niceCredentialMaterial.niceSymMetricSalt() )
                               .build();
    }
} 
