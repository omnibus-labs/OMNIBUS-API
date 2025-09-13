package com.omnibus.infra.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.items.InteriorItem;

public interface InteriorItemRepository extends JpaRepository<InteriorItem, UUID>{
    
} 
