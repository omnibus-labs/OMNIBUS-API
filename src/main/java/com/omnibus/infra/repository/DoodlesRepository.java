package com.omnibus.infra.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.doodles.Doodles;

public interface DoodlesRepository extends JpaRepository<Doodles, UUID>{

    
}
