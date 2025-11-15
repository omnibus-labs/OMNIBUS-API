package com.omnibus.presentation.rest.door.decoration.dto.request.nested;

import java.util.Collections;
import java.util.List;

import com.omnibus.domain.door.decoration.vo.Gradient;

import lombok.Builder;

@Builder
public record GradientRequest(

    PositionRequest begin,

    PositionRequest end,

    List<Double> stops,

    List<String> colors
) {

    public static GradientRequest initialize(){
        return GradientRequest.builder()
                              .begin(PositionRequest.initialize())
                              .end(PositionRequest.initialize())
                              .stops(Collections.emptyList())
                              .colors(Collections.emptyList())
                              .build();
    }

    public Gradient toEntity(){
        return Gradient.builder()
                       .begin(begin.toEntity())
                       .end(end.toEntity())
                       .stops(stops)
                       .colors(colors)
                       .build();
    }

} 