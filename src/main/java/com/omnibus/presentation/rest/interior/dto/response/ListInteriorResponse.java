package com.omnibus.presentation.rest.interior.dto.response;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.interior.Floor;
import com.omnibus.domain.interior.Interior;
import com.omnibus.domain.interior.Prop;
import com.omnibus.domain.interior.Wall;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Builder
public final class ListInteriorResponse {

    @JsonProperty("walls")
    @Builder.Default
    private final List<WallResponse> wallResponses = new ArrayList<WallResponse>();

    @JsonProperty("floors")
    @Builder.Default
    private final List<FloorResponse> floorResponses = new ArrayList<FloorResponse>();

    @JsonProperty("props")
    @Builder.Default
    private final List<PropResponse> propResponses = new ArrayList<PropResponse>();

    public static ListInteriorResponse initalize(){
        return ListInteriorResponse.builder().build();
    }

    public static ListInteriorResponse of(final List<Interior> interiors){
        ListInteriorResponse listInterior = ListInteriorResponse.initalize();

        interiors.forEach(interior -> {
            if(interior instanceof Wall wall){
                listInterior.getWallResponses().add(WallResponse.of(wall));
            }
            if(interior instanceof Floor floor){
                listInterior.getFloorResponses().add(FloorResponse.of(floor));
            }
            if(interior instanceof Prop prop){
                listInterior.getPropResponses().add(PropResponse.of((Prop) prop));
            }
        });

        return listInterior;
    }
}
