package umonaz.omnibus.door.port.out;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.constant.DoorSortBy;

public interface DoorLoader {

    public Page<Door> loadWithPageAndSort(Pageable pageable, DoorSortBy doorSortBy);
} 
