package com.omnibus.repository;

import java.util.Collection;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.timelines.TimeLine;

public interface TimeLineRepository extends JpaRepository<TimeLine, UUID>{

    Integer countByIdIn(Collection<UUID> ids);
}
