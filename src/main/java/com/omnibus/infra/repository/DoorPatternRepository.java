package com.omnibus.infra.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.omnibus.domain.door.DoorPattern;

/**
 * DoorPattern 엔티티 Repository
 * 문 패턴 관련 데이터베이스 접근을 담당
 */
@Repository
public interface DoorPatternRepository extends JpaRepository<DoorPattern, UUID> {
    
    /**
     * 활성화된 패턴 목록 조회 (판매 중인 패턴만)
     * 가격 순으로 정렬 (무료 → 유료 순)
     * 
     * @return 활성화된 패턴 목록
     */
    @Query("SELECT p FROM DoorPattern p " +
           "WHERE p.isActive = true " +
           "ORDER BY p.price ASC, p.createdAt DESC")
    List<DoorPattern> findActivePatterns();
}