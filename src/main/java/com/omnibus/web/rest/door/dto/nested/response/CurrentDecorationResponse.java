package com.omnibus.web.rest.door.dto.nested.response;

import java.util.List;
import java.util.Map;

import com.omnibus.domain.door.vo.CurrentHandle;
import com.omnibus.domain.door.vo.CurrentPaint;
import com.omnibus.domain.door.vo.CurrentSign;
import com.omnibus.domain.door_decoration.Sign;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Builder
@Getter
@RequiredArgsConstructor
public final class CurrentDecorationResponse {

    private final String id;

    private final String imageUrl;

    private final Map<String, Object> settings;
    
    public static CurrentDecorationResponse of(final CurrentHandle currentHandle){
        return CurrentDecorationResponse.builder()
                                    .id(currentHandle.getHandle().getId().toString())
                                    .imageUrl(currentHandle.getHandle().getImage().getFullUrl())
                                    .settings(currentHandle.getSettings())
                                    .build();
    }

    public static CurrentDecorationResponse of(final CurrentPaint currentPaint){
        return CurrentDecorationResponse.builder()
                                    .id(currentPaint.getPaint().getId().toString())
                                    .imageUrl(currentPaint.getPaint().getImage().getFullUrl())
                                    .settings(currentPaint.getSettings())
                                    .build();
    }


    public static List<CurrentDecorationResponse> of(final CurrentSign currentSign){
        return currentSign.getSign().stream()
                                     .map(sign -> 
                                        CurrentDecorationResponse.builder()
                                                                 .id(sign.getId())
                                                                 .imageUrl(sign.getImage().getFullUrl())
                                                                 .settings()
                                                                 .build()
                                     )
    }

}
