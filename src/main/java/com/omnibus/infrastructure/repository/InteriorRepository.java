package com.omnibus.infrastructure.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.interior.Interior;

public interface InteriorRepository extends JpaRepository<Interior, UUID>{

    @Override
    @EntityGraph(attributePaths = {"image"})
    List<Interior> findAll();
} 
