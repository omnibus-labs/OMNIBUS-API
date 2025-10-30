package com.omnibus.presentation.rest.postits.dto.nested;

import com.omnibus.domain.postits.vo.Position;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
@Builder
public final class PositionResponse {

    private final Double dx;

    private final Double dy;

    public static PositionResponse of(Position position){
        return PositionResponse.builder()
                               .dx(position.getDx())
                               .dy(position.getDy())
                               .build();
    }
}
