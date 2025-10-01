package com.omnibus.web.rest.door.dto.nested.request;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import com.omnibus.domain.door.vo.CurrentHandleSettings;
import com.omnibus.infra.annotation.ExistDoorDecoration;
import com.omnibus.infra.annotation.VDUD;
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

    public CurrentHandleSettings toEntity(){
        return CurrentHandleSettings.builder()
                                    .settings(settings)
                                    .build();
    }
   
}
