package com.omnibus.web.rest.door.dto.nested.response;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.omnibus.domain.door.current.CurrentHandle;
import com.omnibus.domain.door.current.CurrentPaint;
import com.omnibus.web.rest.door.dto.RetrievedCurrentSign;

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
        if(Objects.isNull(currentHandle) || Objects.isNull(currentHandle.getHandle())){
            return null;
        }
        return CurrentDecorationResponse.builder()
                                        .id(currentHandle.getHandle().getId().toString())
                                        .imageUrl(currentHandle.getHandle().getImage().getFullUrl())
                                        .settings(currentHandle.getCurrentHandleSettings().getSettings())
                                        .build();
    }

    public static CurrentDecorationResponse of(final CurrentPaint currentPaint){
        if(Objects.isNull(currentPaint) || Objects.isNull(currentPaint.getPaint())){
            return null;
        }
        return CurrentDecorationResponse.builder()
                                        .id(currentPaint.getPaint().getId().toString())
                                        .imageUrl(currentPaint.getPaint().getImage().getFullUrl())
                                        .settings(currentPaint.getCurrentPaintSettings().getSettings())
                                        .build();
    }

    public static List<CurrentDecorationResponse> of(final List<RetrievedCurrentSign> currentSigns){
        if(currentSigns.isEmpty()){
            return List.of();
        }
        return currentSigns.stream()
                           .map( currentSign -> 
                            CurrentDecorationResponse.builder()
                                                     .id(currentSign.getSign().getId().toString())
                                                     .imageUrl(currentSign.getSign().getAssetUrl().getFullUrl())
                                                     .settings(currentSign.getCurrentSignSettings().getSettings())
                                                     .build()
                           ).toList();
    }
    

}
