package com.omnibus.infra.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import com.omnibus.domain.items.RoomItem;

public interface RoomItemRepository extends JpaRepository<RoomItem, UUID>{

}
