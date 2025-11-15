package com.omnibus.infrastructure.persistence;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.timeline.TimeLine;

public interface TimeLineRepository extends JpaRepository<TimeLine, UUID>{

    Integer countByIdIn(Collection<UUID> ids);

    Integer countByIsFavoriteTrueAndIdIn(Collection<UUID> ids);
    
    List<TimeLine> findByIsFavoriteTrue();
}
