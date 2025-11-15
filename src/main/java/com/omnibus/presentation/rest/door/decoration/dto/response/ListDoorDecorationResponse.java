package com.omnibus.presentation.rest.door.decoration.dto.response;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.omnibus.presentation.rest.door.decoration.dto.response.nested.DoorDecorationResponse;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
@JsonPropertyOrder(value = {"paintResponses", "handleResponses", "signResponses"})
public final class ListDoorDecorationResponse {

    @JsonProperty("handles")
    @Builder.Default
    private final List<HandleResponse> handleResponses = new ArrayList<>();

    @JsonProperty("paints")
    @Builder.Default
    private final List<PaintResponse> paintResponses = new ArrayList<>();

    @JsonProperty("signs")
    @Builder.Default
    private final List<SignResponse> signResponses = new ArrayList<>();

    public static ListDoorDecorationResponse of(final List<DoorDecorationResponse> doorDecorationResponses){
        ListDoorDecorationResponse listDoorDecorationResponse = ListDoorDecorationResponse.builder().build();

        doorDecorationResponses.stream()
                               .forEach(doorDecorationResponse -> {
                                if(doorDecorationResponse instanceof HandleResponse handleResponse){
                                    listDoorDecorationResponse.getHandleResponses().add(handleResponse);
                                }
                                if(doorDecorationResponse instanceof PaintResponse paintResponse){
                                    listDoorDecorationResponse.getPaintResponses().add(paintResponse);
                                }
                                if(doorDecorationResponse instanceof SignResponse signResponse){
                                    listDoorDecorationResponse.getSignResponses().add(signResponse);
                                }
                               });

        return listDoorDecorationResponse;
    }

}
