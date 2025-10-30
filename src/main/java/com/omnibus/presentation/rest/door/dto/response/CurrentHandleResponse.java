package com.omnibus.presentation.rest.door.dto.response;

import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.omnibus.domain.door.vo.CurrentHandleSettings;
import com.omnibus.domain.door_decoration.Handle;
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
public final class CurrentHandleResponse extends CurrentDecorationResponse{
    
    public static CurrentHandleResponse of(final Paint paint,final Handle handle, final CurrentHandleSettings currentHandleSettings){
        if(Objects.isNull(handle)){
            return null;
        }

        String imageUrl = null;
        if(Objects.nonNull(paint)){
            Optional<String> findImageUrl = handle.getVariants().keySet().stream()
                                                                         .filter(key -> key.equalsIgnoreCase(paint.getHandleColorName()))
                                                                         .findAny();

            if(findImageUrl.isPresent()){
                imageUrl = handle.getVariants().get(findImageUrl.get()).getFullUrl();
            }
        }

        imageUrl = (Objects.isNull(imageUrl))? handle.getImage().getFullUrl() : imageUrl;

        return CurrentHandleResponse.builder()
                                    .id(handle.getId().toString())
                                    .imageUrl(imageUrl)
                                    .settings(currentHandleSettings.getSettings())
                                    .build();
    }

    public static CurrentHandleResponse of(final Handle handle, final CurrentHandleSettings currentHandleSettings){
        if(Objects.isNull(handle)){
            return null;
        }
        return CurrentHandleResponse.builder()
                                    .id(handle.getId().toString())
                                    .imageUrl(handle.getImage().getFullUrl())
                                    .settings(currentHandleSettings.getSettings())
                                    .build();
    }
}
