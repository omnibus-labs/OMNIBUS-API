package umonaz.omnibus.knock.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.knock.rdb.entity.Knock;

public interface KnockRepository extends JpaRepository<Knock, UUID> {

    boolean existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(
            UUID knockerUserId, UUID doorOwnerUserId, LocalDate freeKnockedOn);

    Optional<Knock> findByPaymentId(String paymentId);

    @Query(
            value =
                    """
            select knock
            from Knock knock
            join fetch knock.knocker knocker
            left join fetch knocker.image
            join fetch knock.doorOwner doorOwner
            left join fetch doorOwner.image
            where knock.id = :knockId
            """)
    Optional<Knock> findWithUsersById(@Param("knockId") UUID knockId);

    @Query(
            value =
                    """
            select knock
            from Knock knock
            join fetch knock.knocker knocker
            left join fetch knocker.image
            where knock.doorOwner.id = :doorOwnerUserId
              and knock.ownerDeletedAt is null
              and knock.expiresAt > :now
              and not exists (
                  select userBlock
                  from UserBlock userBlock
                  where userBlock.blocker.id = :doorOwnerUserId
                    and userBlock.blocked.id = knock.knocker.id
              )
            order by knock.expiresAt desc
            """)
    List<Knock> findReceivedKnocks(@Param("doorOwnerUserId") UUID doorOwnerUserId, @Param("now") LocalDateTime now);

    @Query(
            value =
                    """
            select knock
            from Knock knock
            join fetch knock.doorOwner doorOwner
            left join fetch doorOwner.image
            where knock.knocker.id = :knockerUserId
              and knock.knockerDeletedAt is null
              and knock.visitExpiresAt > :now
            order by knock.grantedAt desc
            """)
    List<Knock> findVisitGrants(@Param("knockerUserId") UUID knockerUserId, @Param("now") LocalDateTime now);

    @Query(
            value =
                    """
            select max(knock.visitExpiresAt)
            from Knock knock
            where knock.knocker.id = :knockerUserId
              and knock.doorOwner.id = :doorOwnerUserId
              and knock.visitExpiresAt > :now
            """)
    Optional<LocalDateTime> findLatestVisitExpiresAt(
            @Param("knockerUserId") UUID knockerUserId,
            @Param("doorOwnerUserId") UUID doorOwnerUserId,
            @Param("now") LocalDateTime now);
}
