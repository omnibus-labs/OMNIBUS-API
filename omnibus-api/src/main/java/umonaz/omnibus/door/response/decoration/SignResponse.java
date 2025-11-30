package umonaz.omnibus.door.response.decoration;

import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;
import umonaz.omnibus.door.response.decoration.nested.DoorDecorationResponse;
import umonaz.omnibus.door.response.decoration.nested.PositionResponse;
import umonaz.omnibus.global.serializer.OptionalToEmptyListSerializer;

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
