package umonaz.omnibus.users.domain.projection;

import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.users.domain.model.entity.Users;

public record UserSearchResult(UUID userId, String name, String userCode, String profileImageUrl, UUID doorId) {

    public static UserSearchResult of(final Users user) {
        return new UserSearchResult(
                user.getId(),
                user.getName(),
                user.getUserCode(),
                Objects.isNull(user.getImage()) ? null : user.getImage().getFullURI(),
                user.getDoor().getId());
    }
}
