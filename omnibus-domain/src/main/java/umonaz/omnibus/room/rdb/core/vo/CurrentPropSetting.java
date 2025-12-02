package umonaz.omnibus.room.rdb.core.vo;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import java.util.HashMap;
import java.util.Map;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.Column;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Embeddable
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Getter
@ToString
public class CurrentPropSetting {

    @Setter(AccessLevel.PUBLIC)
    @Builder.Default
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "current_wall_settings", columnDefinition = "json")
    private Map<String, Object> settings = new HashMap<String, Object>();

}
