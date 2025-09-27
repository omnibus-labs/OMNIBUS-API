package com.omnibus.web.rest.door.dto.nested.request;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import com.omnibus.domain.door.current.CurrentPaint;
import com.omnibus.domain.door.vo.CurrentPaintSettings;
import com.omnibus.infra.annotation.ExistDoorDecoration;

import lombok.Builder;

import static com.omnibus.infra.validator.CrudGroup.*;

@Builder
public record CurrentPaintRequest(

    @ExistDoorDecoration(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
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

    public CurrentPaintSettings toSettings(){
        return CurrentPaintSettings.builder()
                                   .settings(settings)
                                   .build();
    }

    public CurrentPaint toEntity(){
        return CurrentPaint.builder()
                            .currentPaintSettings(
                                CurrentPaintSettings.builder()
                                                    .settings(settings)
                                                    .build()
                            )
                            .build();
    }
}