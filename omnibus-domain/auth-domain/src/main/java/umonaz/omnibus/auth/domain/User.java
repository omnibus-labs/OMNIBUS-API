package umonaz.omnibus.auth.domain;

import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import umonaz.omnibus.users.domain.model.entity.Users;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

@Getter
@Builder
@RequiredArgsConstructor
public class User implements UserDetails, Serializable {

    private final Users userDetail;

    public static User of( Users userDetail ) {
        return User.builder()
                   .userDetail( userDetail )
                   .build();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
                new GrantedAuthority() {
                    @Override
                    public String getAuthority() {
                        return "USER";
                    }
                }
        );
    }

    @Override
    public String getUsername() {
        return userDetail.getId().toString();
    }

    @Override
    public String getPassword() {
        return userDetail.getCiHash();
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return UserDetails.super.isEnabled();
    }
}
