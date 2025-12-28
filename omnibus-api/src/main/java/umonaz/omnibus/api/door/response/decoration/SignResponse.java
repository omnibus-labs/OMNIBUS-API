package umonaz.omnibus.api.door.response.decoration;

import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.api.door.response.decoration.nested.DoorDecorationResponse;
import umonaz.omnibus.api.door.response.decoration.nested.PositionResponse;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;
import umonaz.omnibus.serializer.OptionalToEmptyListSerializer;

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
                            .imageUrl(Objects.isNull(sign.getImage())? Optional.empty(): Optional.of(sign.getImage().getFullURI()))
                            .isPaid(sign.getIsPaid())
                            .price(sign.getPrice())
                            //common
                            .assetUrl(
                                Objects.isNull(sign.getAsset())?
                                Optional.empty():
                                Optional.of(sign.getAsset().getFullURI())
                            )
                            .width(sign.getWidth())
                            .position(PositionResponse.of(sign.getPosition()))
                            .aspectRatio(sign.getAspectRatio())
                            .build();
    }
}
