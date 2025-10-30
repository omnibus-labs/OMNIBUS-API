package com.omnibus.presentation.rest.door.dto.response;

import java.util.List;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.omnibus.domain.door.current.CurrentSign;
import com.omnibus.presentation.rest.door.dto.nested.response.CurrentDecorationResponse;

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
public final class CurrentSignResponse extends CurrentDecorationResponse{

    private final String catalogId;

    public static List<CurrentSignResponse> of(final List<CurrentSign> currentSigns){
        if(currentSigns.isEmpty()){
            return List.of();
        }
        return currentSigns.stream()
                           .map( currentSign -> 
                           (CurrentSignResponse) CurrentSignResponse.builder()
                                                                    .id(currentSign.getSign().getId().toString())
                                                                    .imageUrl(currentSign.getSign().getAsset().getFullUrl())
                                                                    .settings(currentSign.getCurrentSignSetting().getSettings())
                                                                    .catalogId(
                                                                        Objects.isNull(currentSign.getSign())? null : currentSign.getSign().getName()
                                                                    )
                                                                    .build()
                           ).toList();
    }
}
