package com.omnibus.presentation.rest.door.decoration.dto.response;

import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.omnibus.domain.door.decoration.Sign;
import com.omnibus.infrastructure.serializer.OptionalToEmptyListSerializer;
import com.omnibus.presentation.rest.door.decoration.dto.response.nested.DoorDecorationResponse;
import com.omnibus.presentation.rest.door.decoration.dto.response.nested.PositionResponse;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder(toBuilder = true)
public final class SignResponse extends DoorDecorationResponse {

    @JsonSerialize(using = OptionalToEmptyListSerializer.class)
    private final Optional<String> assetUrl;
    
    private final Double width;

    private final PositionResponse position;

    private final Double aspectRatio;

    public static SignResponse of(final Sign sign){
        return SignResponse.builder()
                            //common
                            .id(sign.getId())
                            .name(sign.getName())
                            .imageUrl(Objects.isNull(sign.getImage())? Optional.empty(): Optional.of(sign.getImage().getFullUrl()))
                            .isPaid(sign.getIsPaid())
                            .price(sign.getPrice())
                            //common
                            .assetUrl(
                                Objects.isNull(sign.getAsset())?
                                Optional.empty():
                                Optional.of(sign.getAsset().getFullUrl())
                            )
                            .width(sign.getWidth())
                            .position(PositionResponse.of(sign.getPosition()))
                            .aspectRatio(sign.getAspectRatio())
                            .build();
    }
}
