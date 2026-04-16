package umonaz.omnibus.timeline.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import umonaz.omnibus.timeline.rdb.entity.TimeLine;

public interface TimeLineRepository extends JpaRepository<TimeLine, UUID>{

    Integer countByIdIn(Collection<UUID> ids);

    Integer countByIsFavoriteTrueAndIdIn(Collection<UUID> ids);

    List<TimeLine> findByIsFavoriteTrue();

    @Override
    List<TimeLine> findAll();
}
