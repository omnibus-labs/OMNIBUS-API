package umonaz.omnibus.seed.spec;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.ObjIntConsumer;
import org.springframework.stereotype.Component;
import umonaz.omnibus.ad.domain.model.entity.AdImage;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.domain.model.vo.HandleVariant;
import umonaz.omnibus.interior.rdb.core.constant.FloorType;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.interior.rdb.entity.variant.InteriorVariant;
import umonaz.omnibus.interior.rdb.entity.variant.Option;
import umonaz.omnibus.seed.common.SeedException;
import umonaz.omnibus.seed.util.SeedId;

/**
 * 명세와 asset 목록을 받아 저장할 도메인 엔티티를 만든다.
 *
 * <p>모든 기본키는 명세의 key 에서 유도한다. 같은 key 는 항상 같은 행이 되므로, 시드를 다시 돌려도 중복이 생기지 않는다.
 */
@Component
public class SeedEntityFactory {

    /** 소품이 uiProperties 를 생략했을 때 쓰는 기본 조작 옵션. */
    private static final Map<String, Object> DEFAULT_PROP_UI_PROPERTIES =
            Map.of("anchor", "center", "draggable", true, "rotatable", true, "scalable", false);

    public SeedEntities create(final ResourceSpec spec, final Map<String, Asset> assets) {
        List<DoorDecoration> decorations = new ArrayList<>();
        List<Interior> interiors = new ArrayList<>();
        List<AdImage> adImages = new ArrayList<>();

        nullSafe(spec.paints()).forEach(paint -> decorations.add(toPaint(paint, assets)));
        nullSafe(spec.handles()).forEach(handle -> decorations.add(toHandle(handle, assets)));
        nullSafe(spec.signs()).forEach(sign -> decorations.add(toSign(sign, assets)));

        // 명세에 적은 순서가 곧 꾸미기 탭 순서다. 순서를 적는 필드를 따로 두면 명세와 어긋날 자리가 생긴다.
        forEachOrdered(spec.walls(), (wall, order) -> interiors.add(toWall(wall, assets, order)));
        forEachOrdered(spec.floors(), (floor, order) -> interiors.add(toFloor(floor, assets, order)));
        forEachOrdered(spec.props(), (prop, order) -> interiors.add(toProp(prop, assets, order)));

        nullSafe(spec.flyers()).forEach(flyer -> adImages.add(toAdImage(flyer, assets)));

        return new SeedEntities(decorations, interiors, adImages);
    }

    /**
     * 전단지 이미지 카탈로그 한 행.
     *
     * <p>캠페인은 붙이지 않는다. 1차의 전단지는 광고주 없이 운영자가 넣는 테스트용이라 예산·게재 기간이 없다.
     * 유료 광고가 들어오면 명세에 캠페인을 추가하고 여기서 연결한다.
     */
    private static AdImage toAdImage(final ResourceSpec.FlyerSpec spec, final Map<String, Asset> assets) {
        Timestamp now = Timestamp.from(Instant.now());

        AdImage adImage = AdImage.builder()
                .id(SeedId.of(SeedId.AD_IMAGE, spec.key()))
                .image(image(assets, spec.image()))
                .linkUrl(spec.linkUrl())
                .weight(spec.weightOrDefault())
                .active(true)
                .build();

        // AdImage 는 @SuperBuilder 가 아니라 상위 BasicTime 필드가 빌더에 없다.
        adImage.setCreatedAt(now);
        adImage.setUpdatedAt(now);

        return adImage;
    }

    private static Paint toPaint(final ResourceSpec.PaintSpec spec, final Map<String, Asset> assets) {
        Timestamp now = Timestamp.from(Instant.now());

        Paint paint = Paint.builder()
                .id(SeedId.of(SeedId.DOOR_DECORATION, spec.key()))
                .name(spec.name())
                .handleColorName(spec.handleColorName())
                .paintAspectRatio(spec.aspectRatio())
                .gradient(umonaz.omnibus.decoration.domain.model.vo.Gradient.builder()
                        .begin(decorationPosition(spec.gradient().begin()))
                        .end(decorationPosition(spec.gradient().end()))
                        .stops(spec.gradient().stops())
                        .colors(spec.gradient().colors())
                        .build())
                .isPaid(spec.paid())
                .price(spec.priceOrZero())
                .createdAt(now)
                .updatedAt(now)
                .build();

        paint.assignImage(image(assets, spec.image()));

        return paint;
    }

    private static Handle toHandle(final ResourceSpec.HandleSpec spec, final Map<String, Asset> assets) {
        Timestamp now = Timestamp.from(Instant.now());

        Handle handle = Handle.builder()
                .id(SeedId.of(SeedId.DOOR_DECORATION, spec.key()))
                .name(spec.name())
                .position(decorationPosition(spec.position()))
                .size(spec.size())
                .uiProperties(spec.uiProperties())
                .variants(new HashSet<>())
                .isPaid(spec.paid())
                .price(spec.priceOrZero())
                .createdAt(now)
                .updatedAt(now)
                .build();

        handle.assignImage(image(assets, spec.image()));

        nullSafe(spec.variants()).forEach(variant -> HandleVariant.builder()
                .slot(variant.slot())
                .build()
                .assignImage(image(assets, variant.image()))
                .attachHandle(handle));

        return handle;
    }

    private static Sign toSign(final ResourceSpec.SignSpec spec, final Map<String, Asset> assets) {
        Timestamp now = Timestamp.from(Instant.now());

        Sign sign = Sign.builder()
                .id(SeedId.of(SeedId.DOOR_DECORATION, spec.key()))
                .name(spec.name())
                .width(spec.width())
                .aspectRatio(spec.aspectRatio())
                .position(decorationPosition(spec.position()))
                .isPaid(spec.paid())
                .price(spec.priceOrZero())
                .createdAt(now)
                .updatedAt(now)
                .build();

        sign.assignImage(image(assets, spec.image()));

        return sign;
    }

    private static Wall toWall(final ResourceSpec.WallSpec spec, final Map<String, Asset> assets, final int order) {
        Timestamp now = Timestamp.from(Instant.now());

        Wall wall = Wall.builder()
                .id(SeedId.of(SeedId.INTERIOR, spec.key()))
                .name(spec.name())
                .aspectRatio(spec.aspectRatio())
                .displayOrder(order)
                .uiProperties(Objects.requireNonNullElseGet(spec.uiProperties(), Map::of))
                .gradient(umonaz.omnibus.interior.rdb.core.vo.Gradient.builder()
                        .begin(interiorPosition(spec.gradient().begin()))
                        .end(interiorPosition(spec.gradient().end()))
                        .stops(spec.gradient().stops())
                        .colors(spec.gradient().colors())
                        .build())
                .isPaid(spec.paid())
                .price(spec.priceOrZero())
                .createdAt(now)
                .updatedAt(now)
                .build();

        wall.assignImage(image(assets, spec.image()));

        return wall;
    }

    private static Floor toFloor(final ResourceSpec.FloorSpec spec, final Map<String, Asset> assets, final int order) {
        Timestamp now = Timestamp.from(Instant.now());

        Floor floor = Floor.builder()
                .id(SeedId.of(SeedId.INTERIOR, spec.key()))
                .name(spec.name())
                .floorType(FloorType.of(spec.floorType()))
                .aspectRatio(spec.aspectRatio())
                .displayOrder(order)
                .pattern(Objects.requireNonNullElseGet(spec.pattern(), Map::of))
                .isPaid(spec.paid())
                .price(spec.priceOrZero())
                .createdAt(now)
                .updatedAt(now)
                .build();

        floor.assignImage(image(assets, spec.image()));

        return floor;
    }

    private static Prop toProp(final ResourceSpec.PropSpec spec, final Map<String, Asset> assets, final int order) {
        Timestamp now = Timestamp.from(Instant.now());

        Prop prop = Prop.builder()
                .id(SeedId.of(SeedId.INTERIOR, spec.key()))
                .name(spec.name())
                .width(spec.width())
                .aspectRatio(spec.aspectRatio())
                .displayOrder(order)
                .position(interiorPosition(spec.position()))
                .uiProperties(Objects.requireNonNullElse(spec.uiProperties(), DEFAULT_PROP_UI_PROPERTIES))
                .layerOrder(spec.layerOrder())
                .isPaid(spec.paid())
                .price(spec.priceOrZero())
                .createdAt(now)
                .updatedAt(now)
                .build();

        prop.assignImage(image(assets, spec.image()));

        if (Objects.nonNull(spec.variant())) {
            prop.assignInteriorVariant(toVariant(spec.variant(), assets));
        }

        return prop;
    }

    private static InteriorVariant toVariant(final ResourceSpec.VariantSpec spec, final Map<String, Asset> assets) {
        InteriorVariant variant = InteriorVariant.builder()
                .id(SeedId.of(SeedId.INTERIOR_VARIANT, spec.key()))
                .type(spec.type())
                .defaultOptionName(spec.defaultOption())
                .options(new ArrayList<>())
                .build();

        // InteriorVariant 는 @SuperBuilder 가 아니라 상위 BasicTime 필드가 빌더에 없다.
        Timestamp now = Timestamp.from(Instant.now());
        variant.setCreatedAt(now);
        variant.setUpdatedAt(now);

        forEachOrdered(spec.options(), (option, order) -> Option.builder()
                .name(option.name())
                .swatchColor(option.swatchColor())
                .sortOrder(order)
                .isPaid(option.paid())
                .price(option.priceOrZero())
                .build()
                .assignImage(image(assets, option.image()))
                .attachVariant(variant));

        return variant;
    }

    private static umonaz.omnibus.decoration.domain.model.vo.Position decorationPosition(
            final ResourceSpec.PositionSpec spec) {
        return umonaz.omnibus.decoration.domain.model.vo.Position.builder()
                .dx(spec.dx())
                .dy(spec.dy())
                .build();
    }

    private static umonaz.omnibus.interior.rdb.core.vo.Position interiorPosition(final ResourceSpec.PositionSpec spec) {
        return umonaz.omnibus.interior.rdb.core.vo.Position.builder()
                .dx(spec.dx())
                .dy(spec.dy())
                .build();
    }

    private static Asset image(final Map<String, Asset> assets, final String fileName) {
        Asset asset = assets.get(fileName);

        if (Objects.isNull(asset)) {
            throw new SeedException("명세가 참조하는 이미지의 asset 이 없습니다: " + fileName);
        }

        return asset;
    }

    private static <T> List<T> nullSafe(final List<T> items) {
        return Objects.isNull(items) ? List.of() : items;
    }

    /** 명세에 적힌 자리를 그대로 순서로 넘긴다. */
    private static <T> void forEachOrdered(final List<T> specs, final ObjIntConsumer<T> consumer) {
        List<T> items = nullSafe(specs);

        for (int order = 0; order < items.size(); order++) {
            consumer.accept(items.get(order), order);
        }
    }

    /** 저장 순서가 다른 두 갈래라 나눠서 돌려준다. */
    public record SeedEntities(List<DoorDecoration> decorations, List<Interior> interiors, List<AdImage> adImages) {}
}
