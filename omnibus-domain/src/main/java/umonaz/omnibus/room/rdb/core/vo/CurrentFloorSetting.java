package umonaz.omnibus.room.rdb.core.vo;

import java.util.HashMap;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Embeddable
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@ToString
@Getter
public class CurrentFloorSetting {
    
    @Builder.Default
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "current_floor_settings", columnDefinition = "json")
    private Map<String, Object> settings = new HashMap<String, Object>();

}
