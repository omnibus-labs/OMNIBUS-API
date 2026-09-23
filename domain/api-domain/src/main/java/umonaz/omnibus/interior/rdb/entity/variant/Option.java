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

    /** 팔레트에 찍는 색. 비어 있으면 앱이 이미지에서 색을 뽑아 쓴다. */
    @Column(name = "option_swatch_color")
    private String swatchColor;

    /**
     * 팔레트에 늘어놓는 순서. 앱은 이 자리(colorIndex)로 색을 고른다.
     *
     * <p>스키마(V2026.08.23)가 {@code NOT NULL} 이라 매핑에도 적는다. 적어 두지 않으면 하이버네이트의 스키마 검증이
     * 널 허용 여부는 보지 않아 기동은 통과하고, 자리를 비운 채 저장하는 순간에야 터진다.
     */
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
