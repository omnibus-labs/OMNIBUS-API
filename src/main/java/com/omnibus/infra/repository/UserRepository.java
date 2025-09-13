package com.omnibus.infra.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.omnibus.domain.users.Users;

/**
 * User 엔티티 Repository
 * 사용자 관련 데이터베이스 접근을 담당
 */
@Repository
public interface UserRepository extends JpaRepository<Users, UUID> {
    
    /**
     * 지정된 시간 이전에 마지막으로 로그인한 사용자들 조회
     * (1일 이상 미접속한 사용자 검색용)
     * 
     * @param lastLoginThreshold 마지막 로그인 임계 시간
     * @return 비활성 사용자 목록
     */
    @Query("SELECT u FROM Users u WHERE u.lastLoginAt < :threshold OR u.lastLoginAt IS NULL")
    List<Users> findUsersInactiveForDays(@Param("threshold") LocalDateTime threshold);
    
    /**
     * 지정된 시간 이전에 마지막으로 로그인한 사용자들 조회 (페이징)
     * 
     * @param lastLoginThreshold 마지막 로그인 임계 시간
     * @param pageable 페이징 정보
     * @return 비활성 사용자 목록 (페이징)
     */
    @Query("SELECT u FROM Users u WHERE u.lastLoginAt < :threshold OR u.lastLoginAt IS NULL")
    Page<Users> findUsersInactiveForDays(@Param("threshold") LocalDateTime threshold, Pageable pageable);
    
    /**
     * 특정 기간 내에 로그인한 사용자 수 조회
     * 
     * @param startDate 시작 날짜
     * @param endDate 끝 날짜
     * @return 활성 사용자 수
     */
    @Query("SELECT COUNT(u) FROM Users u WHERE u.lastLoginAt BETWEEN :startDate AND :endDate")
    long countActiveUsersBetween(@Param("startDate") LocalDateTime startDate, 
                                @Param("endDate") LocalDateTime endDate);
    
    /**
     * 공개 식별자로 사용자 조회
     * 
     * @param publicIdentifier 사용자 공개 식별자
     * @return 사용자 정보
     */
    Optional<Users> findByPublicIdentifier(String publicIdentifier);
}