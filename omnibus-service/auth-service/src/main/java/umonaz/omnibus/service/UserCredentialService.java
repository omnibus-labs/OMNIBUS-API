package umonaz.omnibus.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.JwtProvider;
import umonaz.omnibus.auth.domain.Token;
import umonaz.omnibus.auth.domain.User;
import umonaz.omnibus.auth.exception.AuthSessionExpiredException;
import umonaz.omnibus.auth.exception.AuthTokenNotFoundException;
import umonaz.omnibus.auth.port.TokenDeleter;
import umonaz.omnibus.auth.port.TokenLoader;
import umonaz.omnibus.auth.port.TokenSaver;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.port.out.UserLoader;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional( readOnly = true )
public class UserCredentialService implements UserDetailsService {

    // data-jpa -> userJpaLoader
    private final UserLoader userLoader;
    private final TokenLoader tokenLoader;
    private final TokenSaver tokenSaver;
    private final TokenDeleter tokenDeleter;
    private final SecurityContextRepository securityContextRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return User.of( userLoader.loadById( UUID.fromString(username) ) );
    }

    @Transactional
    public Token issueToken( final String userId , final String refreshToken, final HttpServletRequest request, final HttpServletResponse response ) {

        final SecurityContext securityContext = SecurityContextHolder.getContext();

        if( Objects.isNull(securityContext) || Objects.isNull( securityContext.getAuthentication() ) ) {
            throw new AuthSessionExpiredException();
        }

        final UUID uuidUserId = UUID.fromString(userId);

        final Optional<Token> optionalToken = tokenLoader.loadByUserId( uuidUserId );

        final Token.TokenBuilder tokenBuilder = Token.builder()
                                                     .userId( uuidUserId )
                                                     .sessionId( request.getSession(false).getId() );

        if (optionalToken.isPresent() ){

            final String newRefreshToken = JwtProvider.generateRefreshToken(uuidUserId);

            UsernamePasswordAuthenticationToken authentication = (UsernamePasswordAuthenticationToken) securityContext.getAuthentication();

            authentication.setDetails( newRefreshToken );

            securityContext.setAuthentication( authentication );

            securityContextRepository.saveContext( securityContext, request, response );

            return tokenSaver.execute( tokenBuilder.id( optionalToken.get().getId() ).refreshToken( newRefreshToken ).build() );
        }

        return tokenSaver.execute( tokenBuilder.id( UUID.randomUUID() ).refreshToken( refreshToken ).build() );
    }

    @Transactional
    public Token reissueToken( final String refreshToken , final HttpServletRequest request, final HttpServletResponse response ) {
        final Optional<Token> token = tokenLoader.loadByRefreshToken( refreshToken );

        if( token.isEmpty() ){
            throw new AuthTokenNotFoundException();
        }

        Users userDetail = userLoader.loadById( token.get().getUserId() );

        SecurityContext emptySecurityContext = SecurityContextHolder.createEmptyContext();

        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken( userDetail.getId().toString(), null , AuthorityUtils.createAuthorityList("ROLE_USER"));

        emptySecurityContext.setAuthentication(usernamePasswordAuthenticationToken);

        securityContextRepository.saveContext( emptySecurityContext, request ,response );

        final Token newToken = Token.builder()
                                    .id(token.get().getId())
                                    .userId( userDetail.getId() )
                                    .refreshToken( refreshToken )
                                    .sessionId( request.getSession(false).getId() )
                                    .build();

        return tokenSaver.execute( newToken );
    }

    public void certificate(final Users userDetail, final HttpServletRequest request, final HttpServletResponse response ) {
        SecurityContext emptySecurityContext = SecurityContextHolder.createEmptyContext();

        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken( userDetail.getId().toString(), null , AuthorityUtils.createAuthorityList("ROLE_USER"));

        usernamePasswordAuthenticationToken.setDetails( JwtProvider.generateRefreshToken(userDetail.getId()) );

        emptySecurityContext.setAuthentication(usernamePasswordAuthenticationToken);

        securityContextRepository.saveContext( emptySecurityContext, request ,response );
    }


}
