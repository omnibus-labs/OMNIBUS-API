package umonaz.omnibus.api.door.response.door.nested;

import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.door.rdb.core.vo.door.CurrentPaintSetting;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;

@SuperBuilder
@Getter
@RequiredArgsConstructor

/** 직렬화 순서 지정 */
@JsonPropertyOrder({
    "id", "catalogId","imageUrl","settings"
})
public final class CurrentPaintResponse extends CurrentDecorationResponse{

    public static CurrentPaintResponse of(final Paint paint, final CurrentPaintSetting currentPaintSettings){
        if(Objects.isNull(paint)){
            return null;
        }
        return CurrentPaintResponse.builder()
                                   .id(paint.getId().toString())
                                   .imageUrl(paint.getImage().getFullURI())
                                   .settings(currentPaintSettings.getSettings())
                                   .build();
    }
}
