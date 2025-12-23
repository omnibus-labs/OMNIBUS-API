package umonaz.omnibus.api.door.response.decoration.nested;

import java.util.Optional;
import java.util.UUID;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.api.door.response.decoration.HandleResponse;
import umonaz.omnibus.api.door.response.decoration.PaintResponse;
import umonaz.omnibus.api.door.response.decoration.SignResponse;
import umonaz.omnibus.door.rdb.entity.decoration.DoorDecoration;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;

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
            default -> throw new UnsupportedOperationException("예기치 못한 오류가 발생했어요. [record response dto]");
        };
    }
}
