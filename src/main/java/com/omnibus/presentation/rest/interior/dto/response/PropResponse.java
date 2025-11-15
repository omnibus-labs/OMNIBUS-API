package com.omnibus.presentation.rest.interior.dto.response;

import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.interior.Prop;
import com.omnibus.domain.interior.variant.InteriorVariant;
import com.omnibus.presentation.rest.interior.dto.response.nested.PositionResponse;
import com.omnibus.presentation.rest.interior.dto.response.nested.VariantResponse;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder(toBuilder = true)
public final class PropResponse extends InteriorResponse{

    private final Double width;
    
    @JsonProperty("position")
    private final PositionResponse positionResponse;

    private final Double aspectRatio;

    private final Map<String, Object> uiProperties;

    private final Integer layerOrder;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("variant")
    private final VariantResponse variantResponse;

    public static PropResponse of(final Prop prop){
        return PropResponse.builder()
                           //common
                           .id(prop.getId().toString())
                           .name(prop.getName())
                           .imageUrl(prop.getImage() == null ? null : prop.getImage().getFullUrl())
                           .isPaid(prop.getIsPaid())
                           .price(prop.getPrice())
                           //common
                           .width(prop.getWidth())
                           .positionResponse(PositionResponse.of(prop.getPosition()))
                           .aspectRatio(prop.getAspectRatio())
                           .uiProperties(prop.getUiProperties())
                           .layerOrder(prop.getLayerOrder())
                           .variantResponse(Objects.isNull(prop.getVariant())? null: VariantResponse.of(prop.getVariant()))
                           .build();
    }
}
