package com.omnibus.infra.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.omnibus.domain.door.DoorHandle;

/**
 * DoorHandle 엔티티 Repository
 * 문 손잡이 관련 데이터베이스 접근을 담당
 */
@Repository
public interface DoorHandleRepository extends JpaRepository<DoorHandle, UUID> {
    
    /**
     * 활성화된 손잡이 목록 조회 (판매 중인 손잡이만)
     * 가격 순으로 정렬 (무료 → 유료 순)
     * 
     * @return 활성화된 손잡이 목록
     */
    @Query("SELECT h FROM DoorHandle h " +
           "WHERE h.isActive = true " +
           "ORDER BY h.price ASC, h.createdAt DESC")
    List<DoorHandle> findActiveHandles();
}