package umonaz.omnibus.door.rdb.core.vo.door;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import umonaz.omnibus.door.rdb.entity.decoration.Sign;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
public class CurrentSignSetting {
    
    @Builder.Default
    @Column(name = "current_sign_setting", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> settings = new HashMap<String, Object>();

    public CurrentSignSetting of(Sign sign){
        return CurrentSignSetting.builder()
                                  .settings(createSettings(sign))
                                  .build();
    }

    private Map<String, Object> createSettings(Sign sign){
        return new HashMap<>(){
            {
                put("position",
                 Objects.isNull(sign.getPosition())? null : sign.getPosition()
                );

                put("width",
                Objects.isNull(sign.getWidth())? null : sign.getWidth()
                );

                put("aspectRatio",
                Objects.isNull(sign.getAspectRatio())? null : sign.getAspectRatio()
                );
                
                putAll(settings);
            }
        };
    }
}
