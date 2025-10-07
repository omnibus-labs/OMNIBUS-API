package com.omnibus.domain.door.vo;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.omnibus.domain.door_decoration.Sign;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
public class CurrentSignSettings {
    
    @Builder.Default
    @Column(name = "currentSign_setting", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> settings = new HashMap<String, Object>();

    public CurrentSignSettings of(Sign sign){
        return CurrentSignSettings.builder()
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
