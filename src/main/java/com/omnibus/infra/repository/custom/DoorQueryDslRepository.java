package com.omnibus.infra.repository.custom;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.omnibus.domain.door.Door;
import com.omnibus.web.rest.door.constant.DoorSortBy;

@Repository
public interface DoorQueryDslRepository {

    Page<Door> findAll(Pageable pageable, DoorSortBy doorSortBy);
} 
