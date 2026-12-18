package umonaz.omnibus.userblock.projection;

import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.users.domain.model.entity.Users;

public record BlockedUser(UUID userId, String name, String userCode, String profileImageUrl) {

    public static BlockedUser of(final Users blocked) {
        return new BlockedUser(
                blocked.getId(),
                blocked.getName(),
                blocked.getUserCode(),
                Objects.isNull(blocked.getImage()) ? null : blocked.getImage().getFullURI());
    }
}
