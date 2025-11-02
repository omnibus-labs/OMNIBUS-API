package com.omnibus.presentation.rest.room.dto.request.nested;

import static com.omnibus.infrastructure.common.CrudGroup.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import com.omnibus.domain.interior.Prop;
import com.omnibus.domain.room.vo.CurrentPropSetting;
import com.omnibus.infrastructure.annotation.ExistInterior;
import com.omnibus.infrastructure.annotation.VDUD;
import com.omnibus.infrastructure.common.CrudGroup.Create;
import com.omnibus.infrastructure.common.CrudGroup.Update;

import lombok.Builder;

@Builder
public record CurrentPropRequest(

    @ExistInterior(
        message = "해당 ID가 존재하지 않습니다",
        groups = {
            Create.class,
            Update.class
        }
    )
    @VDUD
    String propId,

    Map<String, Object> settings
) {

    public CurrentPropRequest{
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
        if(!(o instanceof CurrentPropRequest)){return false;}
        CurrentPropRequest safeO = (CurrentPropRequest)o;
        return Objects.equals(this.propId(), safeO.propId());
    }

    @Override
    public int hashCode(){
        return Objects.hash(this.propId());
    }
} 