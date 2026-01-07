package umonaz.omnibus.door.rdb.command;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import lombok.Builder;
import umonaz.omnibus.door.rdb.core.constant.DoorSortBy;

@Builder
public record PageCommand(int page, int size, DoorSortBy sort) {

    public static PageCommand of(int page, int size, DoorSortBy sort) {
        return PageCommand.builder()
                       .page(page -1)
                       .size(size)
                       .sort(sort)
                       .build();
    }

    public Pageable getPage(){
        switch(sort){
            case LASTED:
                return PageRequest.of(page, size, Sort.by("createdAt").ascending());

            case RANDOM:
                return PageRequest.of(page, size);
                
            default:
                throw new UnsupportedOperationException("올바른 정렬 방식이 아닙니다.");
        }
    }
} 