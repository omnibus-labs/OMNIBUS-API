package umonaz.omnibus.postit.repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.postit.domain.model.entity.PostItAttachCredit;

public interface PostItAttachCreditRepository extends JpaRepository<PostItAttachCredit, UUID> {

    boolean existsByAuthorIdAndDoorOwnerIdAndFreeAttachedOn(
            UUID authorUserId, UUID doorOwnerUserId, LocalDate freeAttachedOn);

    @Query(
            value =
                    """
            select credit
            from PostItAttachCredit credit
            join fetch credit.author
            join fetch credit.doorOwner
            where credit.paymentId = :paymentId
            """)
    Optional<PostItAttachCredit> findByPaymentId(@Param("paymentId") String paymentId);

    @Query(
            value =
                    """
            select count(credit)
            from PostItAttachCredit credit
            where credit.author.id = :authorUserId
              and credit.doorOwner.id = :doorOwnerUserId
              and credit.paymentId is not null
              and credit.consumedAt is null
            """)
    long countUnconsumedPaid(@Param("authorUserId") UUID authorUserId, @Param("doorOwnerUserId") UUID doorOwnerUserId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            value =
                    """
            select credit
            from PostItAttachCredit credit
            where credit.author.id = :authorUserId
              and credit.doorOwner.id = :doorOwnerUserId
              and credit.paymentId is not null
              and credit.consumedAt is null
            order by credit.createdAt asc, credit.id asc
            """)
    List<PostItAttachCredit> lockOldestUnconsumedPaid(
            @Param("authorUserId") UUID authorUserId,
            @Param("doorOwnerUserId") UUID doorOwnerUserId,
            Pageable pageable);
}
