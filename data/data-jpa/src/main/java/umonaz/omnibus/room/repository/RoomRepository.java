package umonaz.omnibus.room.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.room.rdb.core.constant.VisitPermission;
import umonaz.omnibus.room.rdb.entity.Room;

public interface RoomRepository extends JpaRepository<Room, UUID> {

    /**
     * 방문 권한 한 컬럼만 읽는다.
     *
     * <p>입장 판단은 문 손잡이를 누를 때마다 호출되는 경량 조회다. 방 전체를 읽는 findForRoomById 는 벽·바닥·소품까지 fetch join 하므로
     * 이 용도로는 쓰지 않는다.
     *
     * <p>방을 아직 만들지 않은 사용자는 값이 없다. 호출부가 컬럼 DEFAULT 와 같은 값으로 본다.
     */
    @Query("select room.visitPermission from Room room where room.user.id = :userId")
    Optional<VisitPermission> findVisitPermissionByUserId(UUID userId);
}
