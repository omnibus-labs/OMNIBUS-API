package umonaz.omnibus.door.response.decoration;

import java.util.Objects;
import java.util.Optional;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
import umonaz.omnibus.door.response.decoration.nested.DoorDecorationResponse;
import umonaz.omnibus.door.response.decoration.nested.GradientResponse;

@SuperBuilder(toBuilder = true)
@Getter
public final class PaintResponse extends DoorDecorationResponse{
    
    private final String handleColorName;

    private final Double aspectRatio;
    
    private final GradientResponse gradient;

    public static PaintResponse of(final Paint paint){
        return PaintResponse.builder()
                            //common
                            .id(paint.getId())
                            .name(paint.getName())
                            .imageUrl(Objects.isNull(paint.getImage())? Optional.empty(): Optional.of(paint.getImage().getFullUrl()))
                            .isPaid(paint.getIsPaid())
                            .price(paint.getPrice())
                            //common
                            .handleColorName(paint.getHandleColorName())
                            .aspectRatio(paint.getPaintAspectRatio())
                            .gradient(GradientResponse.of(paint.getGradient()))
                            .build();
    }
}
