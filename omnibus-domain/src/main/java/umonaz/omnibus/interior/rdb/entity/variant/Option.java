package umonaz.omnibus.interior.rdb.entity.variant;

import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import umonaz.omnibus.assets.rdb.entity.Assets;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;

@Entity
@Table(schema = "omnibus",name = "interior_variant_option")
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
    @JoinColumn(name = "variant_id", referencedColumnName = "variant_id", nullable = false)
    private InteriorVariant variant;

    @MapsId(value = "imageId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_image", referencedColumnName = "assets_id", nullable = false)
    private Assets image;

    @Column(name = "option_name")
    private String name;

    @Column(name = "option_is_paid", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isPaid;

    @Column(name = "option_price")
    private Integer price;

    public void setOptionId(InteriorVariant variant, Assets image){
        this.variant = variant;
        this.image = image;
        this.optionId = OptionId.of(image.getId(), variant.getId());
    }
}
