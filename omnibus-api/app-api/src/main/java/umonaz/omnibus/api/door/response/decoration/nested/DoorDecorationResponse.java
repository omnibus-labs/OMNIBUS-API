package umonaz.omnibus.api.door.response.decoration.nested;

import java.util.Optional;
import java.util.UUID;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.api.door.response.decoration.HandleResponse;
import umonaz.omnibus.api.door.response.decoration.PaintResponse;
import umonaz.omnibus.api.door.response.decoration.SignResponse;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.exception.DoorResponseMappingFailedException;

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
        return switch( doorDecoration ) {
            case Paint paint -> PaintResponse.of(paint);
            case Handle handle -> HandleResponse.of(handle);
            case Sign sign -> SignResponse.of(sign);
            default -> throw new DoorResponseMappingFailedException();
        };
    }
}
