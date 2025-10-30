package com.omnibus.presentation.rest.door.dto.response;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.omnibus.domain.door.vo.CurrentPaintSettings;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.presentation.rest.door.dto.nested.response.CurrentDecorationResponse;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@RequiredArgsConstructor

/** 직렬화 순서 지정 */
@JsonPropertyOrder({
    "id", "catalogId","imageUrl","settings"
})
public final class CurrentPaintResponse extends CurrentDecorationResponse{

    public static CurrentPaintResponse of(final Paint paint, final CurrentPaintSettings currentPaintSettings){
        if(Objects.isNull(paint)){
            return null;
        }
        return CurrentPaintResponse.builder()
                                   .id(paint.getId().toString())
                                   .imageUrl(paint.getImage().getFullUrl())
                                   .settings(currentPaintSettings.getSettings())
                                   .build();
    }
}
