package umonaz.omnibus.interior.rdb.entity;

import java.util.HashMap;
import java.util.Map;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.interior.rdb.core.vo.Gradient;

@Entity
@DiscriminatorValue(value = "wall")
@BatchSize(size = 10)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Getter
public class Wall extends Interior{

    @Column(name = "wall_aspect_ratio")
    private Double aspectRatio;

    @Embedded
    private Gradient gradient;

    @Builder.Default
    @Column(name = "wall_ui_properties", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Double> uiProperties = new HashMap<String, Double>();
    
}
