package com.omnibus.web.rest.door.dto.nested.response;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.omnibus.domain.door.vo.CurrentHandleSettings;
import com.omnibus.domain.door.vo.CurrentPaintSettings;
import com.omnibus.domain.door_decoration.Handle;
import com.omnibus.domain.door_decoration.Paint;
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
    
    public static CurrentDecorationResponse of(final Handle handle, final CurrentHandleSettings currentHandleSettings){
        if(Objects.isNull(handle)){
            return null;
        }
        return CurrentDecorationResponse.builder()
                                        .id(handle.getId().toString())
                                        .imageUrl(handle.getImage().getFullUrl())
                                        .settings(currentHandleSettings.getSettings())
                                        .build();
    }

    public static CurrentDecorationResponse of(final Paint paint, final CurrentPaintSettings currentPaintSettings){
        if(Objects.isNull(paint)){
            return null;
        }
        return CurrentDecorationResponse.builder()
                                        .id(paint.getId().toString())
                                        .imageUrl(paint.getImage().getFullUrl())
                                        .settings(currentPaintSettings.getSettings())
                                        .build();
    }

    public static List<CurrentDecorationResponse> of(final List<RetrievedCurrentSign> currentSigns){
        System.out.println("adsfdas");
        System.out.println(currentSigns.size());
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
