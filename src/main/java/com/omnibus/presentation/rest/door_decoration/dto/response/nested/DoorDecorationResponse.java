package com.omnibus.presentation.rest.door_decoration.dto.response.nested;

import java.util.Optional;
import java.util.UUID;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.omnibus.domain.door_decoration.DoorDecoration;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.domain.door_decoration.Sign;
import com.omnibus.infrastructure.exception.InternalServerErrorException;
import com.omnibus.infrastructure.serializer.OptionalToEmptyListSerializer;
import com.omnibus.presentation.rest.door_decoration.dto.response.HandleResponse;
import com.omnibus.presentation.rest.door_decoration.dto.response.PaintResponse;
import com.omnibus.presentation.rest.door_decoration.dto.response.SignResponse;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder(toBuilder = true)
@RequiredArgsConstructor
public abstract class DoorDecorationResponse {

    private final UUID id;

    private final String name;

    private final Optional<String> imageUrl;

    private final Boolean isPaid;

    private final Integer price;

    public static DoorDecorationResponse of(DoorDecoration doorDecoration){
        if(doorDecoration instanceof Paint){
            return PaintResponse.of((Paint) doorDecoration);
        }
        else if(doorDecoration instanceof Handle){
            return HandleResponse.of((Handle) doorDecoration);
        }
        else if(doorDecoration instanceof Sign){
            return SignResponse.of((Sign) doorDecoration);
        }
        else{
            throw new InternalServerErrorException("예기치 못한 오류가 발생했어요. [record response dto]");
        }
    }
}
