package umonaz.omnibus.interior.rdb.entity.variant;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import umonaz.omnibus.asset.domain.model.Asset;

@Entity
@Table(schema = "omnibus", name = "interior_variant_option")
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Setter(AccessLevel.PUBLIC)
@Getter
public class Option {

    @EmbeddedId
    private OptionId optionId;

    @MapsId(value = "variantId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interior_variant_id", referencedColumnName = "interior_variant_id", nullable = false)
    private InteriorVariant variant;

    @MapsId(value = "imageId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "image_id", referencedColumnName = "asset_id", nullable = false)
    private Asset image;

    @Column(name = "option_name")
    private String name;

    @Column(name = "option_swatch_color")
    private String swatchColor;

    @Column(name = "option_sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "option_is_paid", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isPaid;

    @Column(name = "option_price")
    private Integer price;

    public Option assignImage(Asset image) {
        this.image = image;
        return this;
    }

    public void setOptionId(InteriorVariant variant, Asset image) {
        this.variant = variant;
        this.image = image;
        this.optionId = OptionId.of(image.getId(), variant.getId());
    }

    public Option attachVariant(InteriorVariant variant) {
        this.variant = variant;
        variant.getOptions().add(this);
        return this;
    }
}
