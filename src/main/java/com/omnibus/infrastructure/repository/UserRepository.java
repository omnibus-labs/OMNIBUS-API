package com.omnibus.infrastructure.repository;

import java.util.Collection;
import java.util.List;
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
            left join fetch p.image pi
            left join fetch h.image hi
            where u.id = :id
            """
    )
    Optional<Users> findById(UUID id);

    @EntityGraph(attributePaths = {"door","door.currentDoorDecoration","door.user"})
    List<Users> findByIdIn(Collection<UUID> id);


}