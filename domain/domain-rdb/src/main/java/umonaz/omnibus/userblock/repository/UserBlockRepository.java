package umonaz.omnibus.userblock.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import umonaz.omnibus.userblock.rdb.entity.UserBlock;

public interface UserBlockRepository extends JpaRepository<UserBlock, UUID> {

    @Query(
            value =
                    """
            select userBlock
            from UserBlock userBlock
            join fetch userBlock.blocked blocked
            left join fetch blocked.image
            where userBlock.blocker.id = :blockerUserId
            order by userBlock.createdAt desc
            """)
    List<UserBlock> findAllByBlockerId(@Param("blockerUserId") UUID blockerUserId);

    boolean existsByBlockerIdAndBlockedId(UUID blockerUserId, UUID blockedUserId);

    long deleteByBlockerIdAndBlockedId(UUID blockerUserId, UUID blockedUserId);
}
