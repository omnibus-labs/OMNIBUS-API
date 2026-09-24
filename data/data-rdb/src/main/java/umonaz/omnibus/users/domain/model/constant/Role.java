package umonaz.omnibus.users.domain.model.constant;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import umonaz.omnibus.users.exception.UserNotSupportedTypeException;

@Getter
public enum Role {
    USER("USER", "유저"),
    ADMIN("ADMIN", "어드민");

    private final String roleType;
    private final String name;

    Role(final String roleType, final String name) {
        this.roleType = roleType;
        this.name = name;
    }

    public static Role of(final String roleType) {
        return Stream.of(values())
                .filter(role -> role.getRoleType().equalsIgnoreCase(roleType))
                .findAny()
                .orElseThrow(UserNotSupportedTypeException::new);
    }

    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of((GrantedAuthority) () -> roleType);
    }
}
