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
