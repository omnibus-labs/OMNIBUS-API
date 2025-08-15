package com.omnibus.dto.timeline;


import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.omnibus.common.CrudGroup.Update;
import com.omnibus.common.annotation.ExistTimeLines;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record TimeLineOrderRequest(

    @NotBlank(message = "값이 빈 값입니다.", groups = Update.class)
    @NotNull(message = "값이 포함되어야 합니다.", groups = Update.class)
    String date,

    @JsonDeserialize(as = LinkedHashSet.class)
    @ExistTimeLines(message = "값이 하나거나, ID가 존재하지 않습니다", groups = Update.class)
    @NotEmpty(message = "값이 빈 값입니다.", groups = Update.class)
    @NotNull(message = "값이 포함되어야 합니다.", groups = Update.class)
    Set<String> orderedTimeLineIds
) {
    
    @Schema(hidden = true)
    public List<UUID> getUUIDTimeLineIds(){
        return orderedTimeLineIds.stream()
                                 .map(UUID::fromString)
                                 .collect(Collectors.toList());
    } 
}
