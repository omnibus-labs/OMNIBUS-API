package com.omnibus.presentation.rest.interior.dto.response;

import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.interior.Floor;
import com.omnibus.domain.interior.constant.FloorType;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder(toBuilder = true)
public final class FloorResponse extends InteriorResponse{

    @JsonProperty("type")
    private FloorType floorType;

    private Map<String, Object> pattern;

    private Double aspectRatio;

    public static FloorResponse of(final Floor floor){
        return FloorResponse.builder()
                            //common
                            .id(floor.getId().toString())
                            .name(floor.getName())
                            .imageUrl(Objects.isNull(floor.getImage())? null: floor.getImage().getFullUrl())
                            .isPaid(floor.getIsPaid())
                            .price(floor.getPrice())
                            //common
                            .aspectRatio(floor.getAspectRatio())
                            .floorType(floor.getFloorType())
                            .pattern(floor.getPattern())
                            .build();
    }
}
