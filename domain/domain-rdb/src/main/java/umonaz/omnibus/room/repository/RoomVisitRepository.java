package umonaz.omnibus.room.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.room.projection.RoomVisitCount;
import umonaz.omnibus.room.rdb.entity.RoomVisit;

public interface RoomVisitRepository extends JpaRepository<RoomVisit, UUID> {

    @Modifying
    @Query(
            nativeQuery = true,
            value =
                    """
            insert ignore into omnibus.room_visits
                (room_visit_id, created_at, updated_at, owner_user_id, visitor_user_id, visited_on)
            values (:visitId, :now, :now, :ownerUserId, :visitorUserId, :visitedOn)
            """)
    int recordVisit(
            @Param("visitId") UUID visitId,
            @Param("now") LocalDateTime now,
            @Param("ownerUserId") UUID ownerUserId,
            @Param("visitorUserId") UUID visitorUserId,
            @Param("visitedOn") LocalDate visitedOn);

    @Query(
            value =
                    """
            select new umonaz.omnibus.room.projection.RoomVisitCount(
                coalesce(sum(case when visit.visitedOn = :today then 1L else 0L end), 0L),
                count(visit))
            from RoomVisit visit
            where visit.owner.id = :ownerUserId
            """)
    RoomVisitCount countVisits(@Param("ownerUserId") UUID ownerUserId, @Param("today") LocalDate today);
}
