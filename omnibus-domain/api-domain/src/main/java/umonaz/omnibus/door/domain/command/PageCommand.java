package umonaz.omnibus.door.domain.command;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import lombok.Builder;
import umonaz.omnibus.door.domain.model.constant.DoorSortBy;
import umonaz.omnibus.door.exception.DoorInvalidSortTypeException;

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
        return switch (sort) {
            case LASTED -> PageRequest.of(page, size, Sort.by("createdAt").ascending());
            case RANDOM -> PageRequest.of(page, size);
            default -> throw new DoorInvalidSortTypeException();
        };
    }
} 