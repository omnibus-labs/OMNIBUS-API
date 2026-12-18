package umonaz.omnibus.ad.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.ad.domain.model.constant.RewardPurchaseType;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

public interface RewardedAdVerificationRepository extends JpaRepository<RewardedAdVerification, UUID> {

    @Query(
            value =
                    """
            select verification
            from RewardedAdVerification verification
            left join fetch verification.loginUser
            where verification.transactionId = :transactionId
            """)
    Optional<RewardedAdVerification> findByTransactionId(@Param("transactionId") String transactionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            value =
                    """
            select verification
            from RewardedAdVerification verification
            where verification.transactionId = :transactionId
            """)
    Optional<RewardedAdVerification> lockByTransactionId(@Param("transactionId") String transactionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            value =
                    """
            select verification
            from RewardedAdVerification verification
            where verification.loginUser.id = :loginUserId
              and verification.purchaseType = :purchaseType
              and (:doorAdId is null or verification.doorAdId = :doorAdId)
              and (:targetUserId is null or verification.targetUserId = :targetUserId)
              and verification.consumedAt is null
              and verification.signatureVerified = true
            order by verification.createdAt desc, verification.transactionId desc
            """)
    List<RewardedAdVerification> lockUnconsumedByClaim(
            @Param("loginUserId") UUID loginUserId,
            @Param("purchaseType") RewardPurchaseType purchaseType,
            @Param("doorAdId") UUID doorAdId,
            @Param("targetUserId") UUID targetUserId,
            Pageable pageable);
}
