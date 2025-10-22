package com.omnibus.domain.interior;

import java.util.HashMap;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.omnibus.domain.door_decoration.vo.Position;
import com.omnibus.domain.interior.variant.Variant;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue(value = "prop")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Getter
public class Prop extends Interior{

    @OneToOne(mappedBy = "prop", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Variant variant;

    @Column(name = "prop_width")
    private Double width;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "dx", column = @Column(name = "prop_dx")),
        @AttributeOverride(name = "dy", column = @Column(name = "prop_dy"))
    })
    private Position position; 

    @Column(name = "prop_aspect_ratio")
    private Double aspectRatio;

    @Builder.Default
    @Column(name = "prop_ui_properties", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Double> uiProperties = new HashMap<String, Double>();

    @Column(name = "prop_layer_order")
    private Integer layerOrder;

}
