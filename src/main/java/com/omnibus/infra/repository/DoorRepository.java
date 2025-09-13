package com.omnibus.infra.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.omnibus.domain.door.Door;
import com.omnibus.domain.users.Users;

/**
 * Door 엔티티 Repository
 * 문 관련 데이터베이스 접근을 담당
 */
@Repository
public interface DoorRepository extends JpaRepository<Door, UUID> {
    
    /**
     * 피드용 문 목록 조회
     * 성능을 위해 필요한 필드만 fetch join으로 조회
     * 
     * @param pageable 페이징 정보
     * @return 문 목록
     */
    @Query("SELECT d FROM Door d " +
           "LEFT JOIN FETCH d.user u " +
           "LEFT JOIN FETCH d.pattern p " +
           "LEFT JOIN FETCH d.handle h " +
           "WHERE u.primarySetting.isDeceased = false " +
           "ORDER BY d.createdAt DESC")
    List<Door> findDoorsForFeed(Pageable pageable);
    
    /**
     * 사용자별 문 조회
     * 
     * @param userId 사용자 ID
     * @return 문 정보
     */
    @Query("SELECT d FROM Door d " +
           "LEFT JOIN FETCH d.pattern p " +
           "LEFT JOIN FETCH d.handle h " +
           "WHERE d.user.id = :userId")
    Door findByUserId(UUID userId);
    
    /**
     * 활성 사용자 ID 목록 조회 (피드 순서용)
     * 사망하지 않은 사용자들의 ID만 반환
     * 
     * @return 사용자 ID 문자열 목록
     */
    @Query("SELECT CAST(u.id AS string) FROM Door d " +
           "JOIN d.user u " +
           "WHERE u.primarySetting.isDeceased = false " +
           "ORDER BY d.createdAt DESC")
    List<String> findAllActiveUserIds();
    
    /**
     * 사용자로 문 조회
     * 
     * @param user 사용자
     * @return 문 정보
     */
    Optional<Door> findByUser(Users user);
    
    /**
     * 사용자 공개 식별자로 문 조회
     * 
     * @param publicIdentifier 사용자의 공개 식별자
     * @return 문 정보
     */
    @Query("SELECT d FROM Door d " +
           "LEFT JOIN FETCH d.pattern p " +
           "LEFT JOIN FETCH d.handle h " +
           "WHERE d.user.publicIdentifier = :publicIdentifier")
    Optional<Door> findByUser_PublicIdentifier(String publicIdentifier);
}