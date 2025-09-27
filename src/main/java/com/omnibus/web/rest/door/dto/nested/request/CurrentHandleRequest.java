package com.omnibus.web.rest.door.dto.nested.request;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import com.omnibus.domain.door.current.CurrentHandle;
import com.omnibus.domain.door.vo.CurrentHandleSettings;
import com.omnibus.infra.annotation.ExistDoorDecoration;
import lombok.Builder;
import static com.omnibus.infra.validator.CrudGroup.*;

@Builder
public record CurrentHandleRequest(

    @ExistDoorDecoration(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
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

    public CurrentHandleSettings toSettings(){
        return CurrentHandleSettings.builder()
                                    .settings(settings)
                                    .build();
    }
   
    public CurrentHandle toEntity(){
        return CurrentHandle.builder()
                            .currentHandleSettings(
                                CurrentHandleSettings.builder()
                                                     .settings(settings)
                                                     .build()
                            )
                            .build();
    }
}
