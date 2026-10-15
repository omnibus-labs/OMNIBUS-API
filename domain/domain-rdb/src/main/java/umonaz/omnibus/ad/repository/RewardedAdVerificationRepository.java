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

    /**
     * 이 사용자가 이 기능을 이 대상에 쓰려고 받아 둔, 아직 쓰지 않은 리워드. 행을 잠그고 읽는다.
     *
     * <p>앱이 {@code transaction_id} 를 모르기 때문에 필요한 조회다. AdMob SSV 의 {@code transaction_id} 는
     * Google 이 서버 콜백 쿼리 파라미터로만 보내며 클라이언트 SDK 에는 내려오지 않는다(Flutter 의
     * {@code onUserEarnedReward} 는 {@code RewardItem} 만 준다). 그래서 앱이 가진 값 — 로그인 사용자와 무엇을
     * 어디에 쓸 것인지 — 으로 리워드를 찾는다. 이 값들은 광고를 띄울 때 앱이 SSV 옵션의 {@code user_id} 와
     * {@code custom_data} 에 넣어 둔 것이고, Google 이 그대로 콜백에 실어 준다.
     *
     * <p>조회 조건이 곧 소비 조건이다. 서명이 검증됐고, 본인 것이고, 그 기능·대상을 위한 것이고, 아직 쓰지 않은
     * 행만 고른다. {@code consumeBy} 가 보는 것과 같은 조건이라 이 조회를 통과한 행은 소비에서 다시 걸리지
     * 않는다 — 다만 동시 요청이 먼저 소비한 경우는 남으며, 그때는 {@code AD-009} 가 맞는 답이다.
     *
     * <p><b>대상은 기능이 쓰는 칸에만 건다.</b> 전단지 삭제는 {@code doorAdId}, 포스트잇 추가 작성·노크·낙서는
     * {@code targetUserId} 이며, 대상이 없는 기능(「문 주인에게만 공개」·유료 지우개)은 둘 다 비워 부른다.
     * {@code :파라미터 is null} 로 조건 자체를 걷어 내는 것은, 쓰지 않는 칸이 {@code NULL} 이라
     * {@code = NULL} 이 어느 행에도 맞지 않기 때문이다. 대상을 비운 기능이 {@code purchase_type} 만으로
     * 좁혀지는 것은 의도한 동작이다 — 그 기능의 리워드에는 애초에 묶을 대상이 없다.
     *
     * <p>같은 대상으로 광고를 두 번 본 경우 미소비 행이 여럿일 수 있어 <b>가장 최근 것</b>을 쓴다. 남은 행은
     * 그대로 두며 다음 구매에 쓰인다. {@code createdAt} 이 같을 때를 대비해 {@code transactionId} 로 한 번 더
     * 줄을 세운다 — 어느 행이 뽑히든 결과는 같지만, 같은 입력에 같은 행이 나와야 장애를 재현할 수 있다.
     *
     * <p>{@code join fetch} 를 쓰지 않는 이유는 {@link #lockByTransactionId} 와 같다. 비관적 잠금과 함께 쓰면
     * 조인된 테이블까지 잠긴다.
     */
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
