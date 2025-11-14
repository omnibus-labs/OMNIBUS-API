package com.omnibus.presentation.rest.door_decoration.dto.response.nested;

import java.util.List;
import java.util.Objects;

import com.omnibus.domain.door.decoration.vo.Gradient;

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
                               .begin(Objects.isNull(gradient.getBegin())? null : PositionResponse.of(gradient.getBegin()))
                               .end(Objects.isNull(gradient.getEnd())? null: PositionResponse.of(gradient.getEnd()))
                               .stops(gradient.getStops())
                               .colors(gradient.getColors())
                               .build();
    }
}
