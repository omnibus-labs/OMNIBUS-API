package com.omnibus.presentation.rest.door.dto.nested.request;

import static com.omnibus.infrastructure.common.CrudGroup.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.omnibus.domain.door.vo.CurrentSignSettings;
import com.omnibus.infrastructure.annotation.ExistDoorDecoration;
import com.omnibus.infrastructure.annotation.VDUD;

import lombok.Builder;

@Builder
public record CurrentSignRequest(

    @ExistDoorDecoration(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @VDUD
    String signId,

    Map<String, Object> settings
) {

    public CurrentSignRequest{
        if(Objects.isNull(settings)){
            settings = Collections.emptyMap();
        }
    }


    public static CurrentSignRequest toDefault(){
        return CurrentSignRequest.builder().build();
    }
    public CurrentSignSettings toEntity(){
        return CurrentSignSettings.builder()
                           .settings(settings)
                           .build();
    }

    @Override
    public boolean equals(Object o){
        if(Objects.equals(o, this)){return true;}
        if(!(o instanceof CurrentSignRequest)){return false;}
        CurrentSignRequest safeO = (CurrentSignRequest)o;
        return Objects.equals(this.signId(), safeO.signId());
    }

    @Override
    public int hashCode(){
        return Objects.hash(this.signId());
    }
    
}