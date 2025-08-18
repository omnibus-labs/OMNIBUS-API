package com.omnibus.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.omnibus.domain.me.User;

/**
 * User 엔티티 Repository
 * 사용자 관련 데이터베이스 접근을 담당
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    
    // 기본 CRUD 메서드는 JpaRepository에서 제공
    // 필요 시 추가 쿼리 메서드 정의
}