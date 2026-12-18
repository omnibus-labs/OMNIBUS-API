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

@Component
public class SeedEntityFactory {

    private static final Map<String, Object> DEFAULT_PROP_UI_PROPERTIES =
            Map.of("anchor", "center", "draggable", true, "rotatable", true, "scalable", false);

    public SeedEntities create(final ResourceSpec spec, final Map<String, Asset> assets) {
        List<DoorDecoration> decorations = new ArrayList<>();
        List<Interior> interiors = new ArrayList<>();
        List<AdImage> adImages = new ArrayList<>();

        nullSafe(spec.paints()).forEach(paint -> decorations.add(toPaint(paint, assets)));
        nullSafe(spec.handles()).forEach(handle -> decorations.add(toHandle(handle, assets)));
        nullSafe(spec.signs()).forEach(sign -> decorations.add(toSign(sign, assets)));

        forEachOrdered(spec.walls(), (wall, order) -> interiors.add(toWall(wall, assets, order)));
        forEachOrdered(spec.floors(), (floor, order) -> interiors.add(toFloor(floor, assets, order)));
        forEachOrdered(spec.props(), (prop, order) -> interiors.add(toProp(prop, assets, order)));

        nullSafe(spec.flyers()).forEach(flyer -> adImages.add(toAdImage(flyer, assets)));

        return new SeedEntities(decorations, interiors, adImages);
    }

    private static AdImage toAdImage(final ResourceSpec.FlyerSpec spec, final Map<String, Asset> assets) {
        Timestamp now = Timestamp.from(Instant.now());

        AdImage adImage = AdImage.builder()
                .id(SeedId.of(SeedId.AD_IMAGE, spec.key()))
                .image(image(assets, spec.image()))
                .linkUrl(spec.linkUrl())
                .weight(spec.weightOrDefault())
                .active(true)
                .build();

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

    private static <T> void forEachOrdered(final List<T> specs, final ObjIntConsumer<T> consumer) {
        List<T> items = nullSafe(specs);

        for (int order = 0; order < items.size(); order++) {
            consumer.accept(items.get(order), order);
        }
    }

    public record SeedEntities(List<DoorDecoration> decorations, List<Interior> interiors, List<AdImage> adImages) {}
}
