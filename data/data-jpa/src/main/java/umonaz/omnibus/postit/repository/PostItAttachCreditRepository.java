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

    /** 이 날 이 문에 무료를 이미 썼는지. uk_postit_attach_free_daily 를 그대로 짚는다. */
    boolean existsByAuthorIdAndDoorOwnerIdAndFreeAttachedOn(
            UUID authorUserId, UUID doorOwnerUserId, LocalDate freeAttachedOn);

    /** 결제 식별자로 이미 적립한 크레딧을 찾는다. 같은 결제가 두 번 들어와도 하나만 적립하기 위한 조회다. */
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

    /** 이 문에 아직 쓰지 않은 유료 크레딧 수. 무료 행은 만들 때 소비되므로 결제 행만 남는다. */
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

    /**
     * 차감할 유료 크레딧 하나를 잠그고 가져온다. 산 순서대로 쓴다.
     *
     * <p>잠그지 않으면 같은 사람이 같은 문에 동시에 보낸 저장 두 건이 같은 행을 보고 각자 통과한다. 잠금을 놓친 경우까지는
     * {@code PostItAttachCredit#consume} 이 한 번 더 막는다. {@code Pageable} 로 한 건만 잠가 나머지 크레딧까지 기다리게 하지 않는다.
     */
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
