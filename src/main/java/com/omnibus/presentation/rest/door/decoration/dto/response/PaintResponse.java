package com.omnibus.presentation.rest.door.decoration.dto.response;

import java.util.Objects;
import java.util.Optional;

import com.omnibus.domain.door.decoration.Paint;
import com.omnibus.presentation.rest.door.decoration.dto.response.nested.DoorDecorationResponse;
import com.omnibus.presentation.rest.door.decoration.dto.response.nested.GradientResponse;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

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
