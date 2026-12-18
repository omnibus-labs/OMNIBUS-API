package umonaz.omnibus.postit.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.postit.domain.model.entity.OwnerOnlyEntitlement;

public interface OwnerOnlyEntitlementRepository extends JpaRepository<OwnerOnlyEntitlement, UUID> {

    @Query(
            value =
                    """
            select entitlement
            from OwnerOnlyEntitlement entitlement
            join fetch entitlement.user
            where entitlement.paymentId = :paymentId
            """)
    Optional<OwnerOnlyEntitlement> findByPaymentId(@Param("paymentId") String paymentId);

    long countByUserIdAndConsumedAtIsNull(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            value =
                    """
            select entitlement
            from OwnerOnlyEntitlement entitlement
            where entitlement.user.id = :userId
              and entitlement.consumedAt is null
            order by entitlement.createdAt asc, entitlement.id asc
            """)
    List<OwnerOnlyEntitlement> lockOldestUnconsumed(@Param("userId") UUID userId, Pageable pageable);
}
