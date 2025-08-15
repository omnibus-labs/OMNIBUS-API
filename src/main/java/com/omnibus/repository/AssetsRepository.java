package com.omnibus.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.omnibus.domain.Assets;

public interface AssetsRepository extends JpaRepository<Assets, UUID>{
    
    Optional<Assets> findByEncryptFileName(final String encryptFileName);

    List<Assets> findByIdIn(Collection<UUID> ids);
}
