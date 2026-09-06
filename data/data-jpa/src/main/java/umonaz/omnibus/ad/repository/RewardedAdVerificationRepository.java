package umonaz.omnibus.ad.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.ad.domain.model.entity.RewardedAdVerification;

public interface RewardedAdVerificationRepository extends JpaRepository<RewardedAdVerification, UUID> {

    /**
     * transaction_id 로 기록 한 건. 콜백 멱등 확인용이라 잠그지 않는다.
     *
     * <p>{@code loginUser} 를 함께 읽는다. 지연 로딩으로 두면 {@code open-in-view: false} 라
     * 본인 확인 시점에 프록시 초기화가 한 번 더 나간다.
     */
    @Query(
            value =
                    """
            select verification
            from RewardedAdVerification verification
            left join fetch verification.loginUser
            where verification.transactionId = :transactionId
            """)
    Optional<RewardedAdVerification> findByTransactionId(@Param("transactionId") String transactionId);

    /**
     * 소비 대상 기록 한 건. 행을 잠그고 읽는다.
     *
     * <p>잠그지 않으면 같은 리워드를 쓰는 삭제 요청 두 건이 각각 「아직 안 씀」을 보고 통과해, 리워드 하나로
     * 전단지가 둘 지워진다. 엔티티의 {@code consumeBy} 가 한 번 더 막지만 그것은 같은 트랜잭션 안에서만
     * 유효하다.
     *
     * <p>{@code join fetch} 를 쓰지 않는다. 비관적 잠금과 함께 쓰면 조인된 테이블까지 잠기거나 DB 에 따라
     * 거부된다. 본인 확인은 사용자 id 만 있으면 되고, 그 값은 프록시에서 추가 조회 없이 읽힌다.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            value =
                    """
            select verification
            from RewardedAdVerification verification
            where verification.transactionId = :transactionId
            """)
    Optional<RewardedAdVerification> lockByTransactionId(@Param("transactionId") String transactionId);
}
