package umonaz.omnibus;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.security.KeyPair;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

public class JwtProvider {

    private final static Integer expiration = 30;

    // refresh token 발급
    public static String generateRefreshToken( final UUID userId ){
        // Claim = Jwt Token에 들어갈 정보
        Claims claim = Jwts.claims()
                           .add( "userId", userId )
                           .build();

        KeyPair keyPair = Jwts.SIG.ES256.keyPair().build();

        return Jwts.builder()
                   .claims( claim )
                   .issuedAt( Date.from(Instant.now()) )
                   .expiration( Date.from(Instant.now().plus( expiration, ChronoUnit.DAYS ) ) )
                   .signWith(keyPair.getPrivate(), Jwts.SIG.ES256)
                   .compact();
    }

}