package umonaz.omnibus.door.rdb.core.vo.door;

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


@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
public class CurrentHandleSetting {

    @Builder.Default
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "current_handle_setting", columnDefinition = "json")
    private Map<String, Object> settings = new HashMap<String, Object>();
}
