package com.omnibus.dto.timeline;
import java.util.LinkedHashSet;
import java.util.Set;

import com.omnibus.domain.timelines.TimeLine;

import static com.omnibus.common.CrudGroup.*;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TimeLineRequest(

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

    @JsonDeserialize(as = LinkedHashSet.class)  //순서 보장
    Set<String> assetIds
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