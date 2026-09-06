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

    /**
     * 결제 식별자로 이미 적립한 권한을 찾는다. 같은 결제가 두 번 들어와도 크레딧을 하나만 주기 위한 조회다.
     *
     * <p>{@code user} 를 함께 읽는 것은 재시도인지(같은 사람) 남의 결제인지(postIt-009) 가르기 위해서다.
     * 지연 로딩으로 두면 {@code open-in-view: false} 라 판정 시점에 프록시 초기화가 한 번 더 나간다.
     */
    @Query(
            value =
                    """
            select entitlement
            from OwnerOnlyEntitlement entitlement
            join fetch entitlement.user
            where entitlement.paymentId = :paymentId
            """)
    Optional<OwnerOnlyEntitlement> findByPaymentId(@Param("paymentId") String paymentId);

    /** 아직 쓰지 않은 권한의 수. 앱이 「보유 n회」로 그리는 값이다. */
    long countByUserIdAndConsumedAtIsNull(UUID userId);

    /**
     * 차감할 권한 하나를 잠그고 가져온다. 산 순서대로 쓴다.
     *
     * <p>비관적 잠금을 거는 것은 같은 사람의 저장 요청이 겹칠 때 두 요청이 같은 행을 보고 각자 통과하는 것을
     * 막기 위해서다. 크레딧을 잔액 컬럼으로 두지 않은 것과 같은 이유이고, 여기서 잠그지 않으면 행으로 나눈
     * 의미가 사라진다. 잠금을 놓친 경우까지는 {@code OwnerOnlyEntitlement#consume} 이 한 번 더 막는다.
     *
     * <p>{@code Pageable} 로 한 건만 읽는다. JPQL 에 LIMIT 이 없어 쓰는 방법이고,
     * 잠글 행을 하나로 줄여 같은 사용자의 다른 요청이 나머지 권한까지 기다리지 않게 한다.
     */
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
