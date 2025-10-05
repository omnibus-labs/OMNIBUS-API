package com.omnibus.web.rest.door.dto.response;

import java.util.List;
import java.util.Objects;

import com.omnibus.domain.door.current.CurrentSign;
import com.omnibus.web.rest.door.dto.nested.response.CurrentDecorationResponse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@RequiredArgsConstructor
public final class CurrentSignResponse extends CurrentDecorationResponse{

    private final Double top;

    private final Double left;

    private final Double width;

    private final Double aspectRatio;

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
                                                                    .width(
                                                                        Objects.isNull(currentSign.getSign())? null: currentSign.getSign().getSignWidth()
                                                                    )
                                                                    .top(
                                                                        Objects.isNull(currentSign.getSign())? null: currentSign.getSign().getSignTop()
                                                                    )
                                                                    .left(
                                                                        Objects.isNull(currentSign.getSign())? null: currentSign.getSign().getSignLeft()
                                                                    )
                                                                    .aspectRatio(
                                                                        Objects.isNull(currentSign.getSign())? null: currentSign.getSign().getSignAspectRatio()
                                                                    )
                                                                    .build()
                           ).toList();
    }
}
