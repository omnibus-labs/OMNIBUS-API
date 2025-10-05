package com.omnibus.infra.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.omnibus.domain.users.Users;

public interface UserRepository extends JpaRepository<Users, UUID> {

    Page<Users> findAllByIdNot(UUID id, Pageable pageable);

    @Override
    @Query(
        value = 
            """
            select distinct u 
            from Users u
            left join fetch u.door d
            left join fetch u.asset a
            left join fetch d.currentDoorDecoration cdd
            left join fetch cdd.paint p
            left join fetch cdd.handle h
            left join fetch cdd.signs s
            left join fetch s.sign si
            left join fetch p.image pi
            left join fetch h.image hi
            left join fetch si.image sii
            left join fetch si.asset sia
            where u.id = :id
            """
    )
    Optional<Users> findById(UUID id);

}