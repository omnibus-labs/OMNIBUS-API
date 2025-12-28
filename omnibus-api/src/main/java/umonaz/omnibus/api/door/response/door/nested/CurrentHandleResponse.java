package umonaz.omnibus.api.door.response.door.nested;

import java.util.Objects;
import java.util.Optional;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.door.rdb.core.vo.door.CurrentHandleSetting;
import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;
import umonaz.omnibus.door.rdb.entity.variant.HandleVariant;

@SuperBuilder
@Getter
@RequiredArgsConstructor

/** 직렬화 순서 지정 */
@JsonPropertyOrder({
    "id", "catalogId","imageUrl","settings"
})
public final class CurrentHandleResponse extends CurrentDecorationResponse{
    
    public static CurrentHandleResponse of(final Paint paint,final Handle handle, final CurrentHandleSetting currentHandleSettings){
        if(Objects.isNull(handle)){
            return null;
        }

        String imageUrl = null;
        if(Objects.nonNull(paint)){
            Optional<HandleVariant> findImageUrl = handle.getVariants().stream()
                                                                       .filter(variant -> variant.getSlot().equalsIgnoreCase(paint.getHandleColorName()))
                                                                       .findAny();

            if(findImageUrl.isPresent()){
                imageUrl = findImageUrl.get().getImage().getFullURI();
            }
        }

        imageUrl = (Objects.isNull(imageUrl))? handle.getImage().getFullURI() : imageUrl;

        return CurrentHandleResponse.builder()
                                    .id(handle.getId().toString())
                                    .imageUrl(imageUrl)
                                    .settings(currentHandleSettings.getSettings())
                                    .build();
    }

    public static CurrentHandleResponse of(final Handle handle, final CurrentHandleSetting currentHandleSettings){
        if(Objects.isNull(handle)){
            return null;
        }
        return CurrentHandleResponse.builder()
                                    .id(handle.getId().toString())
                                    .imageUrl(handle.getImage().getFullURI())
                                    .settings(currentHandleSettings.getSettings())
                                    .build();
    }
}
