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
                put("top",
                 Objects.isNull(sign.getSignTop())? null : sign.getSignTop()
                );
                
                put("left",
                    Objects.isNull(sign.getSignLeft())? null : sign.getSignLeft()
                );

                put("width",
                Objects.isNull(sign.getSignWidth())? null : sign.getSignWidth()
                );

                put("aspectRatio",
                Objects.isNull(sign.getSignAspectRatio())? null : sign.getSignAspectRatio()
                );
                
                putAll(settings);
            }
        };
    }
}
