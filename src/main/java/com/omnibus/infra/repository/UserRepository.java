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
public interface UserRepository extends JpaRepository<Users, UUID> {}