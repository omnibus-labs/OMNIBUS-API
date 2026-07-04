package umonaz.omnibus.doodle.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import umonaz.omnibus.doodle.domain.model.entity.Doodles;

public interface DoodleRepository extends JpaRepository<Doodles, UUID> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Doodles d WHERE d.authorUser.id = :authorUserId AND d.ownerDoor.id != :excludeDoorId")
    void deleteAllByAuthorUserIdExcludingDoor(UUID authorUserId, UUID excludeDoorId);
}
