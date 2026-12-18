package umonaz.omnibus.interior.rdb.entity;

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
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.interior.rdb.core.vo.Position;
import umonaz.omnibus.interior.rdb.entity.variant.InteriorVariant;
import umonaz.omnibus.interior.rdb.entity.variant.Option;

@Entity
@DiscriminatorValue(value = "prop")
@BatchSize(size = 10)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@Getter
public class Prop extends Interior {

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "interior_variant_id", referencedColumnName = "interior_variant_id", nullable = true)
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

    public Prop assignInteriorVariant(final InteriorVariant variant) {
        this.variant = variant;
        variant.setProp(this);
        return this;
    }

    public Prop setRelationShip(final Asset image, final Option option) {
        if (Objects.isNull(this.variant)) {
            this.variant = InteriorVariant.builder().prop(this).build();
        }

        option.setOptionId(this.variant, image);

        if (Objects.isNull(option.getSortOrder())) {
            option.setSortOrder(this.variant.nextPaletteSlot());
        }

        this.variant.getOptions().add(option);

        return this;
    }
}
