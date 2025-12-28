package umonaz.omnibus.api.room.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.api.room.response.nested.CurrentInteriorResponse;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.room.rdb.core.vo.CurrentFloorSetting;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;


@SuperBuilder
@Getter
@RequiredArgsConstructor

@JsonPropertyOrder(value = {"id", "imageUrl", "settings"})
public final class CurrentFloorResponse extends CurrentInteriorResponse {

    public static CurrentFloorResponse of(final Floor floor, final CurrentFloorSetting currentFloorSetting){
        return CurrentFloorResponse.builder()
                                   .id(floor.getId().toString())
                                   .imageUrl(floor.getImage().getFullURI())
                                   .settings(currentFloorSetting.getSettings())
                                   .build();  
    }
}
