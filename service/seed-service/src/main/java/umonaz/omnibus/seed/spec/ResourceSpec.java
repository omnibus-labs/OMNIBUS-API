package umonaz.omnibus.seed.spec;

import java.util.List;
import java.util.Map;

public record ResourceSpec(
        List<PaintSpec> paints,
        List<HandleSpec> handles,
        List<SignSpec> signs,
        List<WallSpec> walls,
        List<FloorSpec> floors,
        List<PropSpec> props,
        List<FlyerSpec> flyers) {

    public interface Priced {

        Boolean isPaid();

        Integer price();

        default boolean paid() {
            return Boolean.TRUE.equals(isPaid());
        }

        default int priceOrZero() {
            return price() == null ? 0 : price();
        }
    }

    public record PositionSpec(Double dx, Double dy) {}

    public record FlyerSpec(String key, String image, String linkUrl, Integer weight) {

        public int weightOrDefault() {
            return weight == null ? 1 : weight;
        }
    }

    public record GradientSpec(PositionSpec begin, PositionSpec end, List<String> stops, List<String> colors) {}

    public record PaintSpec(
            String key,
            String image,
            String name,
            String handleColorName,
            GradientSpec gradient,
            Double aspectRatio,
            Boolean isPaid,
            Integer price)
            implements Priced {}

    public record HandleVariantSpec(String slot, String image) {}

    public record HandleSpec(
            String key,
            String image,
            String name,
            PositionSpec position,
            Map<String, Double> size,
            Map<String, Double> uiProperties,
            List<HandleVariantSpec> variants,
            Boolean isPaid,
            Integer price)
            implements Priced {}

    public record SignSpec(
            String key,
            String image,
            String name,
            Double width,
            Double aspectRatio,
            PositionSpec position,
            Boolean isPaid,
            Integer price)
            implements Priced {}

    public record WallSpec(
            String key,
            String image,
            String name,
            Double aspectRatio,
            GradientSpec gradient,
            Map<String, Double> uiProperties,
            Boolean isPaid,
            Integer price)
            implements Priced {}

    public record FloorSpec(
            String key,
            String image,
            String name,
            String floorType,
            Double aspectRatio,
            Map<String, Object> pattern,
            Boolean isPaid,
            Integer price)
            implements Priced {}

    public record OptionSpec(String name, String image, String swatchColor, Boolean isPaid, Integer price)
            implements Priced {}

    public record VariantSpec(String key, String type, String defaultOption, List<OptionSpec> options) {}

    public record PropSpec(
            String key,
            String image,
            String name,
            Double width,
            Double aspectRatio,
            PositionSpec position,
            Map<String, Object> uiProperties,
            Integer layerOrder,
            VariantSpec variant,
            Boolean isPaid,
            Integer price)
            implements Priced {}
}
