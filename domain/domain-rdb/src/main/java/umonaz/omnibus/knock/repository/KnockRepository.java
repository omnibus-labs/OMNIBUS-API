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

    /** 오늘 이 사람에게 무료 노크를 이미 썼는지. uk_knocks_free_daily 를 그대로 짚는다. */
    boolean existsByKnockerIdAndDoorOwnerIdAndFreeKnockedOn(
            UUID knockerUserId, UUID doorOwnerUserId, LocalDate freeKnockedOn);

    /** 결제 식별자로 이미 만든 노크를 찾는다. 같은 결제가 두 번 들어와도 노크를 하나만 남기기 위한 조회다. */
    Optional<Knock> findByPaymentId(String paymentId);

    /**
     * 허가·삭제 대상 노크 한 건. 응답에 양쪽 사용자 정보가 필요해 함께 읽는다.
     *
     * <p>지연 로딩으로 두면 {@code open-in-view: false} 라 응답을 만들 때는 세션이 닫혀 있다.
     */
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

    /**
     * 문 주인이 받은 노크 목록. 최근 노크 순.
     *
     * <p>응답 기한이 지난 노크는 빼고 내려준다. 목록에 남겨 두면 앱이 「허가」를 그려 주지만 눌러 봐야 410 이라, 화면과 서버 판단이 어긋난다.
     *
     * <p>허가한 노크는 빼지 않는다. 앱이 같은 타일을 「허가됨」으로 바꿔 두는 화면이라, 허가하자마자 목록에서 사라지면 방금 누른 항목이 통째로 없어진다.
     * 허가 여부는 목록에서 거르는 대신 응답의 {@code granted} 로 알린다. 기준은 응답 기한 하나뿐이다.
     *
     * <p>차단은 컬럼이 아니라 이 조회에서 거른다. 노크를 받은 뒤에 차단하는 경우가 있어 노크 시점에 굳혀 두면 이미 쌓인 알림이 그대로 남는다. 차단당한 쪽에는
     * 아무 신호도 가지 않으므로 노크한 사람은 차단 사실을 알 수 없다.
     */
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

    /**
     * 방문자가 받은 방문 허가 목록. 최근 허가 순.
     *
     * <p>방문 기한이 지난 것은 뺀다. 목록에 남은 항목을 눌렀는데 문이 닫혀 있는 상태를 만들지 않는다.
     */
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

    /**
     * 이 문에 대해 아직 살아 있는 방문 허가 중 가장 늦은 기한.
     *
     * <p>같은 상대에게 유료 노크를 여러 번 보내 허가가 겹칠 수 있어 최댓값을 쓴다. 엔티티 대신 기한만 읽는 것은 방문 가부 판정에 다른 값이 필요 없기
     * 때문이다. 알림을 지웠어도 허가 자체는 살아 있으므로 삭제 여부는 보지 않는다.
     */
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
