package com.omnibus.web.rest.door_decoration.dto.response.nested;

import com.omnibus.domain.door_decoration.vo.Position;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class PositionResponse {

    private final Double x;

    private final Double y;
    
    public static PositionResponse of(final Position position){
        return PositionResponse.builder()
                               .x(position.getX())
                               .y(position.getY())
                               .build();
    }
}
