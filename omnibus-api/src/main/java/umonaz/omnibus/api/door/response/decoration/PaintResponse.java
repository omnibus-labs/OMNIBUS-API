package umonaz.omnibus.api.door.response.decoration;

import java.util.Objects;
import java.util.Optional;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.api.door.response.decoration.nested.DoorDecorationResponse;
import umonaz.omnibus.api.door.response.decoration.nested.GradientResponse;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;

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
                            .imageUrl(Objects.isNull(paint.getImage())? Optional.empty(): Optional.of(paint.getImage().getFullURI()))
                            .isPaid(paint.getIsPaid())
                            .price(paint.getPrice())
                            //common
                            .handleColorName(paint.getHandleColorName())
                            .aspectRatio(paint.getPaintAspectRatio())
                            .gradient(GradientResponse.of(paint.getGradient()))
                            .build();
    }
}
