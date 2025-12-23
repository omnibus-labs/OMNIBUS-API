package umonaz.omnibus.api.room.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.api.room.response.nested.CurrentInteriorResponse;
import umonaz.omnibus.room.rdb.entity.current.CurrentProp;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@SuperBuilder
@Getter
@RequiredArgsConstructor

@JsonPropertyOrder(value = {"id", "imageUrl", "settings"})
public final class CurrentPropResponse extends CurrentInteriorResponse{

    public static List<CurrentPropResponse> of(final List<CurrentProp> currentProps){
        if(currentProps.isEmpty()){
            return List.of();
        }
        return currentProps.stream()
                           .map(currentProp -> (CurrentPropResponse) CurrentPropResponse.builder()
                                                                                        .id(currentProp.getId().getPropId().toString())
                                                                                        .imageUrl(currentProp.getProp().getImage().getFullURI())
                                                                                        .settings(currentProp.getSettings().getSettings())
                                                                                        .build()
                            ).toList();  
    }

}
