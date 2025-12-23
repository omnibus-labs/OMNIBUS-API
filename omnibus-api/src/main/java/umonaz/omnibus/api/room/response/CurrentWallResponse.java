package umonaz.omnibus.api.room.response;


import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.api.room.response.nested.CurrentInteriorResponse;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.room.rdb.core.vo.CurrentWallSetting;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@SuperBuilder
@Getter
@RequiredArgsConstructor

@JsonPropertyOrder(value = {"id", "imageUrl", "settings"})
public final class CurrentWallResponse extends CurrentInteriorResponse {
    
    public static CurrentWallResponse of(final Wall wall, final CurrentWallSetting currentWallSetting){
        return CurrentWallResponse.builder()
                                  .id(wall.getId().toString())
                                  .imageUrl(wall.getImage().getFullURI())
                                  .settings(currentWallSetting.getSettings())
                                  .build();  
    }
}
