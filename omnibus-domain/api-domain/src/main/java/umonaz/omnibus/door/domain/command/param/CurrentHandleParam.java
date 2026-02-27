package umonaz.omnibus.door.domain.command.param;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.door.domain.model.vo.CurrentHandleSetting;

@Builder
public record CurrentHandleParam(

    String handleId,

    Map<String, Object> settings
) {

    public CurrentHandleParam{
        if(Objects.isNull(settings)){
            settings = Collections.emptyMap();
        }
    }

    public static CurrentHandleParam toDefault(){
        return CurrentHandleParam.builder().build();
    }

    public CurrentHandleSetting toEntity(Handle handle){
        return CurrentHandleSetting.builder()
                                    .settings(createSettings(handle))
                                    .build();
    }

    private Map<String, Object> createSettings(Handle handle){
        return new HashMap<>(){
            {
                put("position",
                 Objects.isNull(handle.getPosition())? Collections.emptyMap() : handle.getPosition()
                );
                
                put("size",
                    Objects.isNull(handle.getSize())? Collections.emptyMap() : handle.getSize()
                );

                putAll(settings);
            }
        };
    }

   
}
