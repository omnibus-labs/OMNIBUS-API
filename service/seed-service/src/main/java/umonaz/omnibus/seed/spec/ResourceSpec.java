package umonaz.omnibus.seed.spec;

import java.util.List;
import java.util.Map;

/**
 * {@code seed/resources.yml} 의 자바 표현. 순수 선언만 있고 로직은 없다.
 *
 * <p>여기에 없는 이미지도 폴더에 있으면 asset 행으로는 등록된다. 이 명세는 "그 위에 도메인 엔티티까지 만들 이미지"만 나열한다.
 *
 * <p>{@code key} 는 행의 기본키를 유도하는 이름이라 한 번 정하면 바꾸지 않는다. 바꾸면 다음 실행에서 새 행으로 들어간다.
 */
public record ResourceSpec(
        List<PaintSpec> paints,
        List<HandleSpec> handles,
        List<SignSpec> signs,
        List<WallSpec> walls,
        List<FloorSpec> floors,
        List<PropSpec> props,
        List<FlyerSpec> flyers) {

    /** isPaid / price 를 생략하면 무료로 본다. */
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

    /**
     * 문에 붙는 전단지 이미지 한 종.
     *
     * <p>다른 리소스와 달리 이름(name)이 없다. 사용자에게 이름으로 보이는 자리가 없고, 카탈로그에서 고를 수도
     * 없기 때문이다. 어떤 이미지가 붙을지는 서버가 가중치로 정한다.
     *
     * <p>{@code linkUrl} 은 전단지를 눌렀을 때 열 주소다. 테스트용 이미지는 비워 둘 수 있다.
     * {@code weight} 는 뽑힐 확률이며 생략하면 1(균등)이다.
     */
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

    /** floorType 은 FloorType 상수 이름(none / check / stripe)이다. 앱의 floorPatternIndex 와 1:1 로 맞춘다. */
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

    /** swatchColor 는 팔레트에 찍는 색이다. 생략하면 앱이 이미지에서 색을 뽑아 쓴다. */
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
