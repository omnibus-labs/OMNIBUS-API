package com.omnibus.web.rest.door.dto.nested;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.omnibus.domain.door.vo.CurrentSign;
import com.omnibus.infra.annotation.ExistDoorDecoration;

import static com.omnibus.infra.validator.CrudGroup.*;
public record CurrentSignRequest(

    @ExistDoorDecoration(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @JsonDeserialize(as = LinkedHashSet.class)
    Set<String> signIds,

    Map<String, Object> settings
) {

    public CurrentSignRequest{
        if(Objects.isNull(settings)){
            settings = Collections.emptyMap();
        }
    }

    public CurrentSign toEntity(){
        return CurrentSign.builder()
                           .settings(settings)
                           .build();
    }
}