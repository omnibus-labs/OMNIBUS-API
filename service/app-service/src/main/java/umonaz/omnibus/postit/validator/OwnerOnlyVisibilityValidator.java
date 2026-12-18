package umonaz.omnibus.postit.validator;

import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import umonaz.omnibus.postit.exception.OwnerOnlyVisibilityNotAllowedException;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementConsumer;
import umonaz.omnibus.relation.port.out.RelationLoader;
import umonaz.omnibus.users.domain.model.entity.Users;

@Component
public class OwnerOnlyVisibilityValidator {

    private final RelationLoader relationLoader;
    private final OwnerOnlyEntitlementConsumer ownerOnlyEntitlementConsumer;
    private final boolean requireEntitlement;

    public OwnerOnlyVisibilityValidator(
            final RelationLoader relationLoader,
            final OwnerOnlyEntitlementConsumer ownerOnlyEntitlementConsumer,
            @Value("${omnibus.postit.owner-only.require-entitlement:true}") final boolean requireEntitlement) {
        this.relationLoader = relationLoader;
        this.ownerOnlyEntitlementConsumer = ownerOnlyEntitlementConsumer;
        this.requireEntitlement = requireEntitlement;
    }

    public void validateAndConsume(
            final Boolean requestedVisibleToPublic,
            final Users authorUser,
            final UUID authorUserId,
            final UUID ownerUserId) {

        if (!Boolean.FALSE.equals(requestedVisibleToPublic)) {
            return;
        }

        if (!requireEntitlement) {
            return;
        }

        if (Objects.isNull(authorUserId) || Objects.isNull(ownerUserId)) {
            throw new OwnerOnlyVisibilityNotAllowedException();
        }

        if (relationLoader.existsAcceptedBetween(authorUserId, ownerUserId)) {
            return;
        }

        if (ownerOnlyEntitlementConsumer.consumeOwnerOnlyVisibilityEntitlement(authorUser)) {
            return;
        }

        throw new OwnerOnlyVisibilityNotAllowedException();
    }
}
