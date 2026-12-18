package umonaz.omnibus.room.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;
import umonaz.omnibus.room.rdb.entity.Room;

public interface RoomRepository extends JpaRepository<Room, UUID> {

    @Query("select room.visitPermission from Room room where room.user.id = :userId")
    Optional<VisitPermission> findVisitPermissionByUserId(UUID userId);
}
