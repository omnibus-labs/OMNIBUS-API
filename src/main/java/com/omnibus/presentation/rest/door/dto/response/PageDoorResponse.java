package com.omnibus.presentation.rest.door.dto.response;

import java.util.List;

import org.springframework.data.domain.Page;

import com.omnibus.domain.door.Door;
import com.omnibus.presentation.rest.common.Pagination;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Builder
@Getter
@RequiredArgsConstructor
public final class PageDoorResponse {
    private final List<DoorResponse> nodes;

    private final Pagination pagination;

    public static PageDoorResponse of(final Page<Door> resultPage){
        return PageDoorResponse.builder()
                               .nodes(resultPage.stream().map(DoorResponse::of).toList())
                               .pagination(Pagination.of(resultPage))
                               .build();
    }
}
