package com.omnibus.presentation.rest.timeline.dto.request;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.omnibus.infrastructure.annotation.ExistTimeLines;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.infrastructure.common.CrudGroup.Create;
import com.omnibus.infrastructure.common.CrudGroup.Update;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record TimeLineOrderRequest(

    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    LocalDate date,

    @JsonDeserialize(as = LinkedHashSet.class)
    @ExistTimeLines(message = "값이 단일이거나, 해당 ID가 존재하지 않습니다", groups = Update.class)
    @NotEmpty(message = "값이 빈 값입니다.", groups = Update.class)
    @NotNull(message = "값이 포함되어야 합니다.", groups = Update.class)
    @VDUD
    Set<String> orderedTimeLineIds
) {
    
    @Schema(hidden = true)
    public List<UUID> getUUIDTimeLineIds(){
        return orderedTimeLineIds.stream()
                                 .map(UUID::fromString)
                                 .collect(Collectors.toList());
    } 

    public String getDate(){
        
        if(Objects.isNull(date)){
            return null;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return date.format(formatter);
    }
}
