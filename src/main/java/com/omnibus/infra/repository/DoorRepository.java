package com.omnibus.infra.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.door.Door;

public interface DoorRepository extends JpaRepository<UUID, Door>{

    
} 