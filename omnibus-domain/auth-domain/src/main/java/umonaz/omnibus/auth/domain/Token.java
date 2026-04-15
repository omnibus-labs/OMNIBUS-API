package umonaz.omnibus.auth.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;
import java.util.UUID;

@RedisHash(value = "user:refreshToken", timeToLive = 2592000L)
@Builder
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Token {

    @Id
    private UUID id;

    @Indexed
    private String refreshToken;

    private String sessionId;

    @Indexed
    private UUID userId;

}
