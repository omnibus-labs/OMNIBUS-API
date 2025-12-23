package umonaz.omnibus.api.door.response.door.nested;

import java.util.List;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.door.rdb.entity.current.CurrentSign;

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
                                                                    .imageUrl(currentSign.getSign().getAsset().getFullURI())
                                                                    .settings(currentSign.getCurrentSignSetting().getSettings())
                                                                    .catalogId(
                                                                        Objects.isNull(currentSign.getSign())? null : currentSign.getSign().getName()
                                                                    )
                                                                    .build()
                           ).toList();
    }
}
