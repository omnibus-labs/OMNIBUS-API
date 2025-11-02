package com.omnibus.presentation.rest.room.dto.request.nested;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import com.omnibus.domain.interior.Wall;
import com.omnibus.domain.room.vo.CurrentWallSetting;
import com.omnibus.infrastructure.annotation.ExistInterior;
import com.omnibus.infrastructure.annotation.VDUD;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import lombok.Builder;

@Builder
public record CurrentWallRequest(
    
    @ExistInterior(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @VDUD
    String wallId,

    Map<String, Object> settings
) {

    public CurrentWallRequest{
        if(Objects.isNull(settings)){
            settings = Collections.emptyMap();
        }
    }

    public CurrentWallSetting toEntity(Wall wall){
        return CurrentWallSetting.builder()
                                  .settings(createSettings(wall))
                                  .build();
    }

    private Map<String, Object> createSettings(Wall wall){
        return new HashMap<>(){
            {
                put("aspectRatio", getOrNull(wall.getAspectRatio()));

                putAll(settings);
            }
        };
    }

    private <T> T getOrNull(T obj){
        return Objects.isNull(obj)? null: obj;
    }
} 
