package com.omnibus.dto.timeline;
import java.util.LinkedHashSet;
import java.util.Set;

import com.omnibus.common.CrudGroup.Create;
import com.omnibus.common.CrudGroup.Update;
import com.omnibus.domain.timelines.TimeLine;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record TimeLineRequest(
    @Pattern(
        regexp = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$",
        message ="올바른 데이터 형식이 아닙니다!(yyyy-MM-dd)",
        groups ={
            Create.class,
            Update.class
        }
    )
    @NotBlank(message = "값이 빈 값입니다.",
        groups = {
            Create.class,
            Update.class
        }
    )
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
            Create.class,
            Update.class
    })
    String date,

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

    @JsonProperty("assetIds")
    @JsonDeserialize(as = LinkedHashSet.class)  //순서 보장
    Set<String> assets
) {

    public TimeLine toEntity(final Long order){
        return TimeLine.builder()
                       .date(date)
                       .content(content)
                       .keyword(keyword)
                       .order(order)
                       .build();
    }

}