package com.omnibus.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.door.decoration.variant.HandleVariant;
import com.omnibus.domain.door.decoration.variant.VariantId;

public interface HandleVaraintRepository extends JpaRepository<HandleVariant, VariantId>{
    
}