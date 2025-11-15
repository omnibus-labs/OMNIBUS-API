package com.omnibus.infrastructure.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.postits.Postits;

public interface PostitsRepository extends JpaRepository<Postits, UUID>{
    
}
