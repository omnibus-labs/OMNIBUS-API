package com.omnibus.presentation.rest.interior.dto.response;

import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.interior.Wall;
import com.omnibus.presentation.rest.interior.dto.response.nested.GradientResponse;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder(toBuilder = true)
public final class WallResponse extends InteriorResponse{

    private final Double aspectRatio;

    @JsonProperty("gradient")
    private final GradientResponse gradientResponse;

    private final Map<String, Double> uiProperties;

    public static WallResponse of(final Wall wall){
        return WallResponse.builder()
                            //common
                            .id(wall.getId().toString())
                            .name(wall.getName())
                            .imageUrl(Objects.isNull(wall.getImage())? null: wall.getImage().getFullUrl())
                            .isPaid(wall.getIsPaid())
                            .price(wall.getPrice())
                            //common
                            .aspectRatio(wall.getAspectRatio())
                            .gradientResponse(GradientResponse.of(wall.getGradient()))
                            .uiProperties(wall.getUiProperties())
                            .build();
    }
}
