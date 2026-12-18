package umonaz.omnibus.postit.port.out;

import java.util.UUID;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface OwnerOnlyEntitlementChecker {

    boolean hasOwnerOnlyVisibilityEntitlement(Users user);

    int countRemainingCredits(UUID userId);
}
