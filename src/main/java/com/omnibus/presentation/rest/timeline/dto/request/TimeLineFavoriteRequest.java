package com.omnibus.presentation.rest.timeline.dto.request;

import java.util.LinkedHashSet;
import java.util.Set;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.omnibus.infrastructure.annotation.ExistTimeLines;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.infrastructure.common.CrudGroup.Update;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record TimeLineFavoriteRequest(
    
    @JsonDeserialize(as = LinkedHashSet.class)
    @ExistTimeLines(message = "값이 단일이거나, 즐겨찾기에 없습니다", groups = Update.class, isFavorite = true)
    @NotEmpty(message = "값이 빈 값입니다.", groups = Update.class)
    @NotNull(message = "값이 포함되어야 합니다.", groups = Update.class)
    @VDUD
    Set<String> orderedTimeLineIds
) {
    
    public TimeLineOrderRequest toTimeLineOrderRequest(){
        return TimeLineOrderRequest.builder()
                              .orderedTimeLineIds(orderedTimeLineIds)
                              .build();
    }
} 

