package com.omnibus.domain.interior;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.omnibus.domain.assets.Assets;
import com.omnibus.domain.interior.variant.Option;
import com.omnibus.domain.interior.variant.OptionId;
import com.omnibus.domain.interior.variant.InteriorVariant;
import com.omnibus.domain.interior.vo.Position;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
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
@BatchSize(size = 10)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Getter
public class Prop extends Interior{

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "variant_id", referencedColumnName = "variant_id", nullable = true)
    private InteriorVariant variant;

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
    private Map<String, Object> uiProperties = new HashMap<String, Object>();

    @Column(name = "prop_layer_order")
    private Integer layerOrder;

    public Prop setRelationShip(final InteriorVariant variant){
        this.variant = variant;
        variant.setProp(this);
        return this;
    }

    public Prop setRelationShip(final Assets image,final Option option){
        if(Objects.isNull(this.variant)){
            this.variant = InteriorVariant.builder()
                                  .prop(this)
                                  .build();
        }
        
        option.setOptionId(this.variant,image);
        this.variant.getOptions().add(option);

        return this;
    }
}
