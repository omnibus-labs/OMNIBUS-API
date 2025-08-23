package com.omnibus.dto.timeline;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.omnibus.common.CrudGroup.Create;
import com.omnibus.common.CrudGroup.Update;
import com.omnibus.common.annotation.ExistTimeLines;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record TimeLineFavoriteRequest(
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    LocalDate date,

    @JsonDeserialize(as = LinkedHashSet.class)
    @ExistTimeLines(message = "값이 단일이거나, 즐겨찾기에 없습니다", groups = Update.class, isFavorite = true)
    @NotEmpty(message = "값이 빈 값입니다.", groups = Update.class)
    @NotNull(message = "값이 포함되어야 합니다.", groups = Update.class)
    Set<String> orderedTimeLineIds
) {
    
    public TimeLineOrderRequest toTimeLineOrderRequest(){
        return TimeLineOrderRequest.builder()
                              .date(date)
                              .orderedTimeLineIds(orderedTimeLineIds)
                              .build();
    }
} 

