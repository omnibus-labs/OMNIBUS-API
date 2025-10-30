package com.omnibus.infrastructure.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.doodles.Doodles;

public interface DoodlesRepository extends JpaRepository<Doodles, UUID>{

    
}
