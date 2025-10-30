package com.omnibus.presentation.rest.door.dto;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.presentation.rest.door.constant.DoorSortBy;

import lombok.Builder;

@Builder
public record DoorPage(int page, int size, DoorSortBy sort) {

    public static DoorPage of(int page, int size, DoorSortBy sort) {
        return DoorPage.builder()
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
                throw new BadRequestException("올바른 정렬 방식이 아닙니다.");
        }
    }
} 