package com.omnibus.infra.repository.custom;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.omnibus.domain.door.Door;
import com.omnibus.web.rest.door.constant.DoorSortBy;

public interface DoorRepositoryQueryDsl {

    Page<Door> findPagingAll(Pageable pageable, DoorSortBy doorSortBy);
} 
