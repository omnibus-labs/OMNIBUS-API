package com.omnibus.infra.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.door.CurrentDoorDecoration;

public interface CurrentDoorDecorationRepository extends JpaRepository<CurrentDoorDecoration, UUID>{


}
