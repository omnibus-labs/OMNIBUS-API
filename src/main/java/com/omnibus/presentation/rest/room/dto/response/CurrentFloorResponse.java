package com.omnibus.presentation.rest.room.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.omnibus.domain.interior.Floor;
import com.omnibus.domain.room.vo.CurrentFloorSetting;
import com.omnibus.presentation.rest.room.dto.response.nested.CurrentInteriorResponse;

@SuperBuilder
@Getter
@RequiredArgsConstructor

@JsonPropertyOrder(value = {"id", "imageUrl", "settings"})
public final class CurrentFloorResponse extends CurrentInteriorResponse {

    public static CurrentFloorResponse of(final Floor floor, final CurrentFloorSetting currentFloorSetting){
        return CurrentFloorResponse.builder()
                                   .id(floor.getId().toString())
                                   .imageUrl(floor.getImage().getFullUrl())
                                   .settings(currentFloorSetting.getSettings())
                                   .build();  
    }
}
