package umonaz.omnibus.account.domain.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import lombok.Builder;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;

@Builder
@RedisHash( value = "nice:symmetrickey", timeToLive = 600L )
public record NiceSymmetricKey(

    @Id
    String tokenVersionId,

    NiceSymmetricSalt niceSymmetricSalt
) {} 
