package umonaz.omnibus.room.response;


import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.room.rdb.core.vo.CurrentWallSetting;
import umonaz.omnibus.room.response.nested.CurrentInteriorResponse;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@SuperBuilder
@Getter
@RequiredArgsConstructor

@JsonPropertyOrder(value = {"id", "imageUrl", "settings"})
public final class CurrentWallResponse extends CurrentInteriorResponse {
    
    public static CurrentWallResponse of(final Wall wall, final CurrentWallSetting currentWallSetting){
        return CurrentWallResponse.builder()
                                  .id(wall.getId().toString())
                                  .imageUrl(wall.getImage().getFullUrl())
                                  .settings(currentWallSetting.getSettings())
                                  .build();  
    }
}
