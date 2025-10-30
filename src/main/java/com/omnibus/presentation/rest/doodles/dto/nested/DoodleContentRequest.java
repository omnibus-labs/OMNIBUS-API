package com.omnibus.presentation.rest.doodles.dto.nested;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.omnibus.domain.doodles.vo.DoodleContent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record DoodleContentRequest(
    
    @NotEmpty(message = "값이 빈 값입니다.",
    groups = {
        Create.class,
        Update.class
    })
    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
        Create.class,
        Update.class
    })
    List<Map<String,Double>> path,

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
    String color,

    @NotNull(message = "값이 포함되어야 합니다.",
        groups = {
        Create.class,
        Update.class
    })
    Double width
) {

    public static List<DoodleContent> of(List<DoodleContentRequest> doodleContentRequests){
        return doodleContentRequests.stream()
                                    .map(doodleContentRequest -> doodleContentRequest.toEntity())
                                    .collect(Collectors.toList());
    }

    public DoodleContent toEntity(){
        return DoodleContent.builder()
                            .path(path)
                            .color(color)
                            .width(width)
                            .build();
    }
} 
