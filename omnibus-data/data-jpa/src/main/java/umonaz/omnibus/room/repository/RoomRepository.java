package umonaz.omnibus.room.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.room.rdb.entity.Room;

public interface RoomRepository extends JpaRepository<Room, UUID> {}
