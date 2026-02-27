package umonaz.omnibus.door.domain.command.param;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;


import lombok.Builder;
import umonaz.omnibus.door.domain.model.vo.CurrentSignSetting;

@Builder
public record CurrentSignParam(

    String signId,

    Map<String, Object> settings
) {

    public CurrentSignParam{
        if(Objects.isNull(settings)){
            settings = Collections.emptyMap();
        }
    }


    public static CurrentSignParam toDefault(){
        return CurrentSignParam.builder().build();
    }
    public CurrentSignSetting toEntity(){
        return CurrentSignSetting.builder()
                           .settings(settings)
                           .build();
    }

    @Override
    public boolean equals(Object o){
        if(Objects.equals(o, this)){return true;}
        if(!(o instanceof CurrentSignParam)){return false;}
        CurrentSignParam safeO = (CurrentSignParam)o;
        return Objects.equals(this.signId(), safeO.signId());
    }

    @Override
    public int hashCode(){
        return Objects.hash(this.signId());
    }
    
}