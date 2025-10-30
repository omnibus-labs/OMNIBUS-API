package com.omnibus.presentation.rest.timeline.dto.request;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import com.omnibus.domain.timeline.TimeLine;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.infrastructure.common.CrudGroup.Create;
import com.omnibus.infrastructure.common.CrudGroup.Update;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import com.fasterxml.jackson.annotation.JsonFormat;

@Builder
public record TimeLineRequest(
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    LocalDate date,

    @NotBlank(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String keyword,

    @NotBlank(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String content,

    Boolean isFavorite,

    @JsonProperty("assetIds")
    @JsonDeserialize(as = LinkedHashSet.class)  //순서 보장
    @VDUD
    Set<String> assets
) {

    public String getDate(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return date.format(formatter);
    }

    public TimeLine toEntity(final Long order){
        return TimeLine.builder()
                       .date(getDate())
                       .content(content)
                       .keyword(keyword)
                       .order(order)
                       .isFavorite(Objects.isNull(isFavorite)? false : isFavorite)                                                                                                                                                               
                       .build();
    }

}