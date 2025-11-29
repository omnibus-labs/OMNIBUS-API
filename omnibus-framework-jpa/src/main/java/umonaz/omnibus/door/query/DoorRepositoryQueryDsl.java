package umonaz.omnibus.door.query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import umonaz.omnibus.door.rdb.core.constant.DoorSortBy;
import umonaz.omnibus.door.rdb.entity.Door;

public interface DoorRepositoryQueryDsl {

    Page<Door> findPagingAll(Pageable pageable, DoorSortBy doorSortBy);
} 
