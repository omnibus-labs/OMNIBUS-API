package umonaz.omnibus.postit.entitlement;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import umonaz.omnibus.postit.domain.model.entity.OwnerOnlyEntitlement;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementChecker;
import umonaz.omnibus.postit.port.out.OwnerOnlyEntitlementConsumer;
import umonaz.omnibus.postit.repository.OwnerOnlyEntitlementRepository;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.utils.KstTime;

@Component
@RequiredArgsConstructor
public class CreditBasedOwnerOnlyEntitlement implements OwnerOnlyEntitlementChecker, OwnerOnlyEntitlementConsumer {

    private final OwnerOnlyEntitlementRepository ownerOnlyEntitlementRepository;

    @Override
    public boolean hasOwnerOnlyVisibilityEntitlement(final Users user) {
        if (Objects.isNull(user) || Objects.isNull(user.getId())) {
            return false;
        }
        return hasUnlimitedPlan(user) || countRemainingCredits(user.getId()) > 0;
    }

    @Override
    public int countRemainingCredits(final UUID userId) {
        if (Objects.isNull(userId)) {
            return 0;
        }
        return Math.toIntExact(ownerOnlyEntitlementRepository.countByUserIdAndConsumedAtIsNull(userId));
    }

    @Override
    public boolean consumeOwnerOnlyVisibilityEntitlement(final Users user) {
        if (Objects.isNull(user) || Objects.isNull(user.getId())) {
            return false;
        }

        if (hasUnlimitedPlan(user)) {
            return true;
        }

        final List<OwnerOnlyEntitlement> oldest =
                ownerOnlyEntitlementRepository.lockOldestUnconsumed(user.getId(), PageRequest.of(0, 1));

        return !oldest.isEmpty() && oldest.getFirst().consume(now());
    }

    private boolean hasUnlimitedPlan(final Users user) {
        return Objects.nonNull(user.getPrimarySetting())
                && Boolean.TRUE.equals(user.getPrimarySetting().getIsPremium());
    }

    private LocalDateTime now() {
        return ZonedDateTime.now(KstTime.ZONE).toLocalDateTime();
    }
}
