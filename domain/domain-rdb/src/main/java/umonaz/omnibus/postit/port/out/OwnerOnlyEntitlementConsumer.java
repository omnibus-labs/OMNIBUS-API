package umonaz.omnibus.postit.port.out;

import umonaz.omnibus.users.domain.model.entity.Users;

public interface OwnerOnlyEntitlementConsumer {

    boolean consumeOwnerOnlyVisibilityEntitlement(Users user);
}
