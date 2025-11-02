package com.omnibus.presentation.rest.room.dto.request.nested;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import com.omnibus.domain.interior.Floor;
import com.omnibus.domain.room.vo.CurrentFloorSetting;
import com.omnibus.infrastructure.annotation.ExistInterior;
import com.omnibus.infrastructure.annotation.VDUD;

import lombok.Builder;
import static com.omnibus.infrastructure.common.CrudGroup.*;

@Builder
public record CurrentFloorRequest(
        
    @ExistInterior(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @VDUD
    String floorId,

    Map<String, Object> settings
) {

    public CurrentFloorRequest{
        if(Objects.isNull(settings)){
            settings = Collections.emptyMap();
        }
    }

    public CurrentFloorSetting toEntity(Floor floor){
        return CurrentFloorSetting.builder()
                                  .settings(createSettings(floor))
                                  .build();
    }

    private Map<String, Object> createSettings(Floor floor){
        return new HashMap<>(){
            {
                put("name", getOrNull(floor.getName()));
                
                put("floorType", getOrNull(floor.getFloorType()));

                put("aspectRatio", getOrNull(floor.getAspectRatio()));

                putAll(settings);
            }
        };
    }

    private <T> T getOrNull(T obj){
        return Objects.isNull(obj)? null: obj;
    }
} 
