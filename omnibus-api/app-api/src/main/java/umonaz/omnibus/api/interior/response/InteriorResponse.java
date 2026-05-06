package umonaz.omnibus.api.interior.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.interior.exception.InteriorInvalidTypeException;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;

@Getter
@RequiredArgsConstructor
@SuperBuilder(toBuilder = true)
public abstract class InteriorResponse {

    private final String id;

    private final String name;

    private final Boolean isPaid;
    
    private final String imageUrl;

    private final Integer price;

    public static InteriorResponse of(final Interior interior){
        return switch( interior ) {
            case Wall wall -> WallResponse.of(wall);
            case Floor floor -> FloorResponse.of(floor);
            case Prop prop -> PropResponse.of(prop);
            default -> throw new InteriorInvalidTypeException();
        };
    }

}
