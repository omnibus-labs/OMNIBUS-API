package com.omnibus.presentation.rest.door.dto.nested.request;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import com.omnibus.domain.door.vo.CurrentHandleSettings;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.infrastructure.annotation.ExistDoorDecoration;
import com.omnibus.infrastructure.annotation.VDUD;

import lombok.Builder;

@Builder
public record CurrentHandleRequest(

    @ExistDoorDecoration(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @VDUD
    String handleId,

    Map<String, Object> settings
) {

    public CurrentHandleRequest{
        if(Objects.isNull(settings)){
            settings = Collections.emptyMap();
        }
    }

    public static CurrentHandleRequest toDefault(){
        return CurrentHandleRequest.builder().build();
    }

    public CurrentHandleSettings toEntity(Handle handle){
        return CurrentHandleSettings.builder()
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
