package com.omnibus.web.rest.door.dto.response;

import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.omnibus.domain.door.vo.CurrentHandleSettings;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.web.rest.door.dto.nested.response.CurrentDecorationResponse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@RequiredArgsConstructor
public final class CurrentHandleResponse extends CurrentDecorationResponse{

    @JsonProperty("position")
    private final Map<String,Double> positionResponse;

    @JsonProperty("size")
    private final Map<String, Double> sizeResponse;
    
    public static CurrentHandleResponse of(final Handle handle, final CurrentHandleSettings currentHandleSettings){
        if(Objects.isNull(handle)){
            return null;
        }
        return CurrentHandleResponse.builder()
                                    .id(handle.getId().toString())
                                    .imageUrl(handle.getImage().getFullUrl())
                                    .settings(currentHandleSettings.getSettings())
                                    .positionResponse(handle.getPosition())
                                    .sizeResponse(handle.getSize())
                                    .build();
    }
}
