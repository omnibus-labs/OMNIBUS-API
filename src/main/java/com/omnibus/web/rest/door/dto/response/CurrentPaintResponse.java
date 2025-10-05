package com.omnibus.web.rest.door.dto.response;

import java.util.Objects;

import com.omnibus.domain.door.vo.CurrentPaintSettings;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.web.rest.door.dto.nested.response.CurrentDecorationResponse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@RequiredArgsConstructor
public final class CurrentPaintResponse extends CurrentDecorationResponse{

    private final String handleColorName;

    private final Double aspectRatio;

    public static CurrentPaintResponse of(final Paint paint, final CurrentPaintSettings currentPaintSettings){
        if(Objects.isNull(paint)){
            return null;
        }
        return CurrentPaintResponse.builder()
                                   .id(paint.getId().toString())
                                   .imageUrl(paint.getImage().getFullUrl())
                                   .settings(currentPaintSettings.getSettings())
                                   .handleColorName(paint.getHandleColorName())
                                   .aspectRatio(paint.getPaintAspectRatio())
                                   .build();
    }
}
