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

    /**
     * 소품에 색상 옵션 한 벌을 붙인다. 색상 변형이 아직 없으면 여기서 만든다.
     *
     * <p>팔레트 자리를 지정하지 않은 옵션은 맨 뒤에 붙인다. 예전에는 자리를 비운 채 저장했다. 앱은 팔레트의 배열
     * 위치(colorIndex)로 색을 고르고 첫 자리를 소품 탭 썸네일로 쓰는데, 비워 두면 새로 등록한 색이 0 번을 차지해
     * 기본색을 밀어낸다. {@code option_sort_order} 가 {@code NOT NULL} 이라 저장 자체가 실패하기도 한다.
     *
     * <p>이미 자리가 정해진 옵션은 건드리지 않는다. 시드는 명세에 적힌 순서를 그대로 실어 보낸다.
     */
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
