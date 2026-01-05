package umonaz.omnibus.door.rdb.command.param;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.door.rdb.core.vo.door.CurrentPaintSetting;
import umonaz.omnibus.door.rdb.entity.decoration.Paint;

@Builder
public record CurrentPaintParam(

    String paintId,

    Map<String, Object> settings
) {

    public CurrentPaintParam{
        if(Objects.isNull(settings)){
            settings = Collections.emptyMap();
        }
    }

    public static CurrentPaintParam toDefault(){
        return CurrentPaintParam.builder().build();
    }

    public CurrentPaintSetting toEntity(Paint paint){
        return CurrentPaintSetting.builder()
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