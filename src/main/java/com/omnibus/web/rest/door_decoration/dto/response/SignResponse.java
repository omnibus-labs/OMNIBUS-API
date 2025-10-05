package com.omnibus.web.rest.door_decoration.dto.response;

import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.infra.serializer.OptionalToEmptyListSerializer;
import com.omnibus.web.rest.door_decoration.dto.response.nested.DoorDecorationResponse;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder(toBuilder = true)
public final class SignResponse extends DoorDecorationResponse {

    @JsonSerialize(using = OptionalToEmptyListSerializer.class)
    private final Optional<String> assetUrl;
    
    private final Double width;

    private final Double top;

    private final Double left;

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
                            .width(sign.getSignWidth())
                            .top(sign.getSignTop())
                            .left(sign.getSignLeft())
                            .aspectRatio(sign.getSignAspectRatio())
                            .build();
    }
}
