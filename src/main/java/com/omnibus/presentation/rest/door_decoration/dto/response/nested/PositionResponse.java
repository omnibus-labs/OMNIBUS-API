package com.omnibus.presentation.rest.door_decoration.dto.response.nested;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.door_decoration.vo.Position;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class PositionResponse {

    @JsonProperty("x")
    private final Double dx;

    @JsonProperty("y")
    private final Double dy;
    
    public static PositionResponse of(final Position position){
        return PositionResponse.builder()
                               .dx(position.getDx())
                               .dy(position.getDy())
                               .build();
    }
}
