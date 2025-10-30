package com.omnibus.presentation.rest.door.dto.nested.request;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import com.omnibus.domain.door.vo.CurrentPaintSettings;
import com.omnibus.domain.door_decoration.Paint;
import com.omnibus.infrastructure.annotation.ExistDoorDecoration;
import com.omnibus.infrastructure.annotation.VDUD;

import lombok.Builder;

@Builder
public record CurrentPaintRequest(

    @ExistDoorDecoration(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @VDUD
    String paintId,

    Map<String, Object> settings
) {

    public CurrentPaintRequest{
        if(Objects.isNull(settings)){
            settings = Collections.emptyMap();
        }
    }

    public static CurrentPaintRequest toDefault(){
        return CurrentPaintRequest.builder().build();
    }

    public CurrentPaintSettings toEntity(Paint paint){
        return CurrentPaintSettings.builder()
                                   .settings(createSettings(paint))
                                   .build();
    }

    private Map<String, Object> createSettings(Paint paint){
        
        return new HashMap<>(){
            {
                put("handleColorName",
                 Objects.isNull(paint.getHandleColorName())? null : paint.getHandleColorName()
                );
                
                put("aspectRatio",
                    Objects.isNull(paint.getPaintAspectRatio())? null : paint.getPaintAspectRatio()
                );

                putAll(settings);
            }
        };
    }

}