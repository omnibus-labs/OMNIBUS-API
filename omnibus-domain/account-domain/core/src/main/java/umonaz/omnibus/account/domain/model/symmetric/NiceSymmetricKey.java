package umonaz.omnibus.account.domain.model.symmetric;

import java.time.Duration;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import umonaz.omnibus.account.domain.credential.NiceCredentialMaterial;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;
import umonaz.omnibus.client.properties.NiceProperties;
import umonaz.omnibus.client.response.NiceAuthResponseBody;

@RedisHash(value = "nice:symmetrickey", timeToLive = 600L)
@Builder
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class NiceSymmetricKey{

    private final static @Getter Duration ttl = Duration.ofSeconds( 600L );

    private final static String redisHashKey = "nice:symmetrickey:";

    @Id
    private String tokenVersionId;

    private NiceSymmetricContext niceSymmetricContext;

    public static String getId( final String tokenVersionId ) {
        return redisHashKey.concat(tokenVersionId);

    }

    public String getId() {
        return redisHashKey.concat(tokenVersionId);
    }
    
    public static NiceSymmetricKey of( NiceAuthResponseBody responseBody, NiceSymmetricSalt niceSymmetricSalt, NiceProperties niceProperties ) {
        return NiceSymmetricKey.builder()
                               .tokenVersionId( responseBody.tokenVersionId() )
                               .niceSymmetricContext( NiceSymmetricContext.of(niceSymmetricSalt, niceProperties.requestNo()) )
                               .build();
    }

    public static NiceSymmetricKey of( final NiceCredentialMaterial niceCredentialMaterial ) {
        return NiceSymmetricKey.builder()
                               .tokenVersionId( niceCredentialMaterial.niceAuthResponseBody().tokenVersionId() )
                               .niceSymmetricContext( NiceSymmetricContext.of( niceCredentialMaterial.niceSymMetricSalt(), niceCredentialMaterial.niceProperties().requestNo() ) )
                               .build();
    }
} 
