package umonaz.omnibus.room.rdb.command.param;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.room.rdb.core.vo.CurrentFloorSetting;

@Builder
public record CurrentFloorParam(
        
    String floorId,

    Map<String, Object> settings
) {

    public CurrentFloorParam{
        if(Objects.isNull(settings)){
            settings = Collections.emptyMap();
        }
    }

    public CurrentFloorSetting toEntity(Floor floor){
        return CurrentFloorSetting.builder()
                                  .settings(createSettings(floor))
                                  .build();
    }

    private Map<String, Object> createSettings(Floor floor){
        return new HashMap<>(){
            {
                put("name", getOrNull(floor.getName()));
                
                put("floorType", getOrNull(floor.getFloorType()));

                put("aspectRatio", getOrNull(floor.getAspectRatio()));

                putAll(settings);
            }
        };
    }

    private <T> T getOrNull(T obj){
        return Objects.isNull(obj)? null: obj;
    }
} 
