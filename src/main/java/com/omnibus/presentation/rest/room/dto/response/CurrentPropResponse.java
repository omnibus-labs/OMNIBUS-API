package com.omnibus.presentation.rest.room.dto.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.omnibus.domain.room.current.CurrentProp;
import com.omnibus.presentation.rest.room.dto.response.nested.CurrentInteriorResponse;

@SuperBuilder
@Getter
@RequiredArgsConstructor

@JsonPropertyOrder(value = {"id", "imageUrl", "settings"})
public final class CurrentPropResponse extends CurrentInteriorResponse{

    public static List<CurrentPropResponse> of(final List<CurrentProp> currentProps){
        if(currentProps.isEmpty()){
            return List.of();
        }
        return currentProps.stream()
                           .map(currentProp -> (CurrentPropResponse) CurrentPropResponse.builder()
                                                                                        .id(currentProp.getId().getPropId().toString())
                                                                                        .imageUrl(currentProp.getProp().getImage().getFullUrl())
                                                                                        .settings(currentProp.getSettings().getSettings())
                                                                                        .build()
                            ).toList();  
    }

}
