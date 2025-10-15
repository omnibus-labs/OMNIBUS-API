package com.omnibus.domain.door_decoration;

import java.util.HashMap;
import java.util.Map;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.common.converter.MapAttributeConverter;
import com.omnibus.domain.door_decoration.vo.Position;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue(value = "handle")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Getter
public class Handle extends DoorDecoration{


    @Embedded
    @AttributeOverrides(
        {
            @AttributeOverride(name = "dx", column = @Column(name = "handle_dx")),
            @AttributeOverride(name = "dy", column = @Column(name = "handle_dy"))
        }
    )
    private Position position;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "handle_variants",
        joinColumns = @JoinColumn(name = "door_element_id", referencedColumnName = "door_element_id", unique = false),
        inverseJoinColumns = @JoinColumn(name = "assets_id", referencedColumnName = "assets_id", unique = false)
    )
    @BatchSize(size = 10)
    @MapKeyColumn(name = "slot", nullable = false)
    @Builder.Default
    private Map<String, Assets> variants = new HashMap<String,Assets>();

    @Builder.Default
    @Convert(converter = MapAttributeConverter.class)
    @Column(name = "size", columnDefinition = "text")
    private Map<String, Double> size = new HashMap<String,Double>();
    
    @Builder.Default
    @Column(name = "ui_properties", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Double> uiProperties = new HashMap<String,Double>();
}
