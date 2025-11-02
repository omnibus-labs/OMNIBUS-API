package com.omnibus.presentation.rest.room.dto.response;

import com.omnibus.domain.interior.Wall;
import com.omnibus.domain.room.vo.CurrentWallSetting;
import com.omnibus.presentation.rest.room.dto.response.nested.CurrentInteriorResponse;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@SuperBuilder
@Getter
@RequiredArgsConstructor

@JsonPropertyOrder(value = {"id", "imageUrl", "settings"})
public final class CurrentWallResponse extends CurrentInteriorResponse {
    
    public static CurrentWallResponse of(final Wall wall, final CurrentWallSetting currentWallSetting){
        return CurrentWallResponse.builder()
                                  .id(wall.getId().toString())
                                  .imageUrl(wall.getImage().getFullUrl())
                                  .settings(currentWallSetting.getSettings())
                                  .build();  
    }
}
