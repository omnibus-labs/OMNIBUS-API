package umonaz.omnibus.ad.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.ad.domain.model.entity.DoorAd;
import umonaz.omnibus.ad.domain.projection.DoorAdAttachTarget;
import umonaz.omnibus.door.domain.projection.DoorPosition;

public interface DoorAdRepository extends JpaRepository<DoorAd, UUID> {

    /**
     * 삭제 대상 전단지 한 건. 응답과 이력에 필요한 연관을 함께 읽는다.
     *
     * <p>{@code open-in-view: false} 라 지연 로딩으로 두면 응답을 만들 때 세션이 닫혀 있다.
     */
    @Query(
            value =
                    """
            select doorAd
            from DoorAd doorAd
            join fetch doorAd.door
            join fetch doorAd.doorOwner
            join fetch doorAd.adImage adImage
            left join fetch adImage.image
            left join fetch adImage.campaign
            where doorAd.id = :doorAdId
            """)
    Optional<DoorAd> findWithDetailsById(@Param("doorAdId") UUID doorAdId);

    /**
     * 문에 붙어 있는 전단지 목록. 붙은 순서대로.
     *
     * <p>삭제된 전단지는 빠진다. 조회 응답의 ads[] 가 곧 화면에 그려질 목록이다.
     */
    @Query(
            value =
                    """
            select doorAd
            from DoorAd doorAd
            join fetch doorAd.adImage adImage
            left join fetch adImage.image
            where doorAd.door.id = :doorId
              and doorAd.status = umonaz.omnibus.ad.domain.model.constant.DoorAdStatus.ACTIVE
            order by doorAd.attachedAt asc
            """)
    List<DoorAd> findActiveByDoorId(@Param("doorId") UUID doorId);

    /**
     * 전단지를 붙여야 할 문 목록.
     *
     * <p>기준은 문 주인의 {@code lastLoginAt} 이다. 아직 한 번도 채워지지 않은 사용자는 제외한다. 마이그레이션이
     * 배포 시점으로 채우므로 이 조건에 걸리는 것은 그 이후에 생긴 예외적인 행뿐이고, 기준 없이 붙이면 미접속
     * 기간을 계산할 수 없다.
     *
     * <p>상한에 도달한 문은 여기서 뺀다. 뒤에서 걸러도 되지만, 상한에 걸린 문이 계속 후보로 올라오면 나눠 읽는
     * 한 페이지가 그 문들로 채워져 정작 붙일 문이 뒤로 밀린다.
     *
     * <p>부착 시각의 최댓값은 지워진 전단지까지 포함해 센다. 지운 순간 이 값이 과거로 돌아가면 밀린 주기가
     * 한꺼번에 다시 붙는다.
     */
    @Query(
            value =
                    """
            select new umonaz.omnibus.ad.domain.projection.DoorAdAttachTarget(
                door.id,
                doorOwner.id,
                doorOwner.lastLoginAt,
                (select count(active) from DoorAd active
                  where active.door.id = door.id
                    and active.status = umonaz.omnibus.ad.domain.model.constant.DoorAdStatus.ACTIVE),
                (select max(attached.attachedAt) from DoorAd attached where attached.door.id = door.id))
            from Users doorOwner
            join doorOwner.door door
            where doorOwner.lastLoginAt is not null
              and doorOwner.lastLoginAt < :idleThreshold
              and (select count(active) from DoorAd active
                    where active.door.id = door.id
                      and active.status = umonaz.omnibus.ad.domain.model.constant.DoorAdStatus.ACTIVE)
                  < :maxActivePerDoor
            order by doorOwner.lastLoginAt asc
            """)
    List<DoorAdAttachTarget> findAttachTargets(
            @Param("idleThreshold") LocalDateTime idleThreshold,
            @Param("maxActivePerDoor") long maxActivePerDoor,
            Pageable pageable);

    /** 여러 문에 붙어 있는 전단지 좌표. 새 자리를 고를 때 겹침을 피하려고 읽는다. */
    @Query(
            value =
                    """
            select new umonaz.omnibus.door.domain.projection.DoorPosition(
                doorAd.door.id, doorAd.position.dx, doorAd.position.dy)
            from DoorAd doorAd
            where doorAd.door.id in :doorIds
              and doorAd.status = umonaz.omnibus.ad.domain.model.constant.DoorAdStatus.ACTIVE
            """)
    List<DoorPosition> findActivePositionsByDoorIds(@Param("doorIds") Collection<UUID> doorIds);
}
