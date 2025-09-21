package com.omnibus.web.rest.door_decoration.dto.response.nested;

import java.util.List;

import com.omnibus.domain.door_decoration.vo.Gradient;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@Builder
@RequiredArgsConstructor
public final class GradientResponse {

    private final PositionResponse begin;
    
    private final PositionResponse end;

    private final List<Double> stops;

    private final List<String> colors;

    public static GradientResponse of(final Gradient gradient){
        return GradientResponse.builder()
                               .begin(PositionResponse.of(gradient.getBegin()))
                               .end(PositionResponse.of(gradient.getEnd()))
                               .stops(gradient.getStops())
                               .colors(gradient.getColors())
                               .build();
    }
}
