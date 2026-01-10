package umonaz.omnibus.door.rdb.port.out;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import umonaz.omnibus.door.rdb.core.constant.DoorSortBy;
import umonaz.omnibus.door.rdb.entity.Door;

public interface DoorLoader {

    public Page<Door> loadWithPageAndSort(Pageable pageable, DoorSortBy doorSortBy);
} 
