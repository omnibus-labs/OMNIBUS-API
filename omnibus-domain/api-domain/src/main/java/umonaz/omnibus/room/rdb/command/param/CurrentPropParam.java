package umonaz.omnibus.room.rdb.command.param;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import lombok.Builder;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.room.rdb.core.vo.CurrentPropSetting;

@Builder
public record CurrentPropParam(

    String propId,

    Map<String, Object> settings
) {

    public CurrentPropParam{
        if(Objects.isNull(settings)){
            settings = Collections.emptyMap();
        }
    }

    public CurrentPropSetting toEntity(){
        return CurrentPropSetting.builder()
                                 .settings(settings)
                                 .build();
    }

    public CurrentPropSetting toEntity(Prop prop){
        return CurrentPropSetting.builder()
                                 .settings(createSettings(prop))
                                 .build();
    }
    
    public Map<String, Object> createSettings(Prop prop){
        return new HashMap<>(){
            {
                put("name", getOrNull(prop.getName()));

                put("selectedColorName", getOrNull(prop.getVariant(), (variant) -> variant.getDefaultOptionName()));

                put("position", getOrNull(prop.getPosition(), (position) -> position));

                put("isFlipped", false);
                
                putAll(settings);
            }
        };
    }

    private <T> T getOrNull(T obj){
        return Objects.isNull(obj)? null: obj;
    }

    private <T, R> R getOrNull(T obj, Function<? super T, ? extends R> function){
        return Objects.isNull(obj)? null: function.apply(obj);
    }

    @Override
    public boolean equals(Object o){
        if(o == this){return true;}
        if(!(o instanceof CurrentPropParam)){return false;}
        CurrentPropParam safeO = (CurrentPropParam)o;
        return Objects.equals(this.propId(), safeO.propId());
    }

    @Override
    public int hashCode(){
        return Objects.hash(this.propId());
    }
} 