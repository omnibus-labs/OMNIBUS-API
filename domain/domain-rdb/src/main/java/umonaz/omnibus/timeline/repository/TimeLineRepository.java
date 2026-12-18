package umonaz.omnibus.timeline.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;

public interface TimeLineRepository extends JpaRepository<TimeLine, UUID> {

    Integer countByUserIdAndIdIn(UUID user_id, Collection<UUID> id);

    Integer countByUserIdAndIsFavoriteTrueAndIdIn(UUID user_id, Collection<UUID> id);

    List<TimeLine> findByUserIdAndIsFavoriteTrue(UUID user_id);

    List<TimeLine> findAllByUserId(UUID userId);

    List<TimeLine> findAllByUserId(UUID userId, Sort sort);

    List<TimeLine> findAllByUserIdAndIdIn(UUID userId, Collection<UUID> id);

    Optional<TimeLine> findByIdAndUserId(UUID id, UUID userId);

    void deleteByIdAndUserId(UUID id, UUID userId);

    boolean existsByImages_Id(final UUID assetId);
}
