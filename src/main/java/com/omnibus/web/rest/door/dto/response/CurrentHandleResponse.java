package com.omnibus.web.rest.door.dto.response;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.omnibus.domain.door.vo.CurrentHandleSettings;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.web.rest.door.dto.nested.response.CurrentDecorationResponse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@RequiredArgsConstructor

/** 직렬화 순서 지정 */
@JsonPropertyOrder({
    "id", "catalogId","imageUrl","settings"
})
public final class CurrentHandleResponse extends CurrentDecorationResponse{
    
    public static CurrentHandleResponse of(final Handle handle, final CurrentHandleSettings currentHandleSettings){
        if(Objects.isNull(handle)){
            return null;
        }
        return CurrentHandleResponse.builder()
                                    .id(handle.getId().toString())
                                    .imageUrl(handle.getImage().getFullUrl())
                                    .settings(currentHandleSettings.getSettings())
                                    .build();
    }
}
