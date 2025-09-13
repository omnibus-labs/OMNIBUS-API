package com.omnibus.infra.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.doors.DoorElement;

public interface DoorElementRepository extends JpaRepository<DoorElement, UUID>{

    
} 
