package umonaz.omnibus.seed;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.variant.Option;
import umonaz.omnibus.seed.resource.ResourceScanner;
import umonaz.omnibus.seed.resource.SeedResource;
import umonaz.omnibus.seed.spec.ResourceSpec;
import umonaz.omnibus.seed.spec.ResourceSpecLoader;
import umonaz.omnibus.seed.spec.SeedEntityFactory;

/**
 * 방 꾸미기 소품 카탈로그가 기획표 그대로인지 확인한다.
 *
 * <p>앱은 배열 위치로 소품과 색을 고른다. 소품 탭은 props 배열 순서대로 그리고, 색상 팔레트는 options 배열 위치를 colorIndex 로 쓴다. 조회 순서는 보장되지
 * 않으므로 순서를 값으로 들고 있어야 한다.
 *
 * <p>실제로 순서가 흔들려 탭에 다른 소품이 뜨고, 팔레트에서 고른 색과 다른 이미지가 칠해지는 사고가 있었다.
 */
class PropCatalogTest {

    /** 기획이 정한 소품 탭 순서. */
    private static final List<String> TAB_ORDER =
            List.of("Address Book", "Desk & Chair", "Book Shelf", "Rug", "Floor Lamp", "Lamp", "Wall Clock");

    /**
     * 기획 시안(my room 방 꾸미기 tab1~tab7)이 정한 색상 팔레트. 배열 위치가 곧 앱의 colorIndex 다.
     *
     * <p>tab2_책상 · tab3_책선반은 갈색, tab7_시계는 민트가 첫 색이다. 이 셋은 첫 색의 그림이 {@code _0} 이 아니라 소품의 대표 이미지도 함께
     * 옮겨야 한다.
     */
    private static final Map<String, List<String>> SWATCHES_BY_PROP = Map.of(
            "Address Book", List.of("#EF4546"),
            "Desk & Chair", List.of("#CE9B63", "#363636", "#FAFAFA", "#FFF1DA"),
            "Book Shelf", List.of("#CE9B63", "#363636", "#FAFAFA", "#FFF1DA"),
            "Rug", List.of("#FFF1DA", "#4B2E29"),
            "Floor Lamp", List.of("#363636", "#FAFAFA", "#FFF1DA"),
            "Lamp", List.of("#7F8C8D"),
            "Wall Clock", List.of("#CEE5D0", "#363636"));

    /** 기획 시안의 소품 탭 썸네일. 팔레트 첫 색의 그림이 그대로 썸네일이 된다. */
    private static final Map<String, String> THUMBNAIL_BY_PROP = Map.of(
            "Address Book", "book_0.png",
            "Desk & Chair", "desk_chair_brown.png",
            "Book Shelf", "book_shelf_brown.png",
            "Rug", "rug_0.png",
            "Floor Lamp", "floor_lamp_0.png",
            "Lamp", "lamp_0.png",
            "Wall Clock", "clock_mint.png");

    private final ResourceSpec spec = new ResourceSpecLoader(new ClassPathResource("seed/resources.yml")).load();

    private final List<SeedResource> resources = new ResourceScanner("http://localhost/api/asset/").scan(spec);

    private final SeedEntityFactory.SeedEntities entities = new SeedEntityFactory()
            .create(spec, resources.stream().collect(Collectors.toMap(SeedResource::fileName, SeedResource::asset)));

    @Test
    @DisplayName("소품 탭 순서가 기획표 그대로다 — book 부터 clock 까지")
    void props_carryTheTabOrderPlanningAskedFor() {
        assertThat(props().sorted(java.util.Comparator.comparing(Interior::getDisplayOrder))
                        .map(Interior::getName))
                .containsExactlyElementsOf(TAB_ORDER);
    }

    @Test
    @DisplayName("소품마다 노출 순서가 하나씩 매겨진다 — 빈 자리도 겹치는 자리도 없다")
    void props_carryDistinctDisplayOrder() {
        assertThat(props().map(Interior::getDisplayOrder)).containsExactlyInAnyOrder(0, 1, 2, 3, 4, 5, 6);
    }

    @Test
    @DisplayName("색상 팔레트의 색과 순서가 기획표와 같다 — 이미지를 크롭하지 않아도 된다")
    void props_carrySwatchColorsInPlanningOrder() {
        assertThat(swatchesByProp()).containsExactlyInAnyOrderEntriesOf(SWATCHES_BY_PROP);
    }

    @Test
    @DisplayName("팔레트 자리(colorIndex)가 옵션마다 하나씩 순서대로 매겨진다")
    void props_carryDistinctOptionSortOrder() {
        assertThat(propsWithVariant()).allSatisfy(prop -> {
            List<Integer> sortOrders = prop.getVariant().getOptions().stream()
                    .map(Option::getSortOrder)
                    .toList();

            assertThat(sortOrders)
                    .containsExactlyElementsOf(java.util.stream.IntStream.range(0, sortOrders.size())
                            .boxed()
                            .toList());
        });
    }

    @Test
    @DisplayName("팔레트 첫 자리가 기본 옵션이다 — 탭 썸네일과 방에 놓이는 색이 같아야 한다")
    void props_defaultOptionSitsAtTheFrontOfThePalette() {
        assertThat(propsWithVariant()).allSatisfy(prop -> assertThat(
                        prop.getVariant().getOptions().getFirst().getName())
                .isEqualTo(prop.getVariant().getDefaultOptionName()));
    }

    @Test
    @DisplayName("팔레트 첫 색의 그림이 소품 대표 이미지와 같다 — 썸네일이 어긋나던 책상·책장·시계 교정")
    void props_firstPaletteEntryUsesTheSameImageAsTheProp() {
        assertThat(propsWithVariant()).allSatisfy(prop -> assertThat(
                        fileName(prop.getVariant().getOptions().getFirst().getImage()))
                .isEqualTo(fileName(prop.getImage())));
    }

    @Test
    @DisplayName("소품 탭 썸네일이 기획 시안의 그림이다 — 책상·책선반은 갈색, 시계는 민트")
    void props_thumbnailMatchesThePlanningMockup() {
        assertThat(props().collect(Collectors.toMap(Interior::getName, prop -> fileName(prop.getImage()))))
                .containsExactlyInAnyOrderEntriesOf(THUMBNAIL_BY_PROP);
    }

    @Test
    @DisplayName("book_shelf 가 로컬 에셋과 같은 크기로 그려진다 — 세로로 길쭉하던 값 교정")
    void bookShelf_carriesTheAspectRatioTheAppDrawsWith() {
        Prop bookShelf = props().filter(prop -> "Book Shelf".equals(prop.getName()))
                .findFirst()
                .orElseThrow();

        assertThat(bookShelf.getWidth()).isEqualTo(0.2159);
        assertThat(bookShelf.getAspectRatio()).isEqualTo(0.7833);
    }

    @Test
    @DisplayName("lamp 가 카탈로그에 있다 — 이미지만 있고 소품이 없어 탭에서 빠져 있었다")
    void lamp_isPartOfTheCatalog() {
        Prop lamp = props().filter(prop -> "Lamp".equals(prop.getName()))
                .findFirst()
                .orElseThrow();

        assertThat(fileName(lamp.getImage())).isEqualTo("lamp_0.png");
        assertThat(lamp.getWidth()).isEqualTo(0.0903);
        assertThat(lamp.getAspectRatio()).isEqualTo(0.8544);
        assertThat(lamp.getLayerOrder()).isEqualTo(4);
    }

    @Test
    @DisplayName("색상 변형 이미지가 자기 소품의 이미지 무리를 벗어나지 않는다")
    void props_variantImagesStayWithinTheirOwnFamily() {
        assertThat(propsWithVariant()).allSatisfy(prop -> {
            // 무리 이름은 팔레트 안의 _0 그림에서 얻는다. 소품 대표 이미지는 기획이 정한 첫 색이라
            // 갈색(desk_chair_brown)·민트(clock_mint)일 수 있어 기준으로 쓸 수 없다.
            String family = prop.getVariant().getOptions().stream()
                    .map(option -> fileName(option.getImage()))
                    .filter(image -> image.endsWith("_0.png"))
                    .map(image -> image.replace("_0.png", ""))
                    .findFirst()
                    .orElseThrow();

            assertThat(prop.getVariant().getOptions())
                    .extracting(option -> fileName(option.getImage()))
                    .allSatisfy(image -> assertThat(image).startsWith(family));

            assertThat(fileName(prop.getImage())).startsWith(family);
        });
    }

    private Map<String, List<String>> swatchesByProp() {
        return propsWithVariant()
                .collect(Collectors.toMap(Interior::getName, prop -> prop.getVariant().getOptions().stream()
                        .map(Option::getSwatchColor)
                        .toList()));
    }

    private Stream<Prop> props() {
        return entities.interiors().stream().filter(Prop.class::isInstance).map(Prop.class::cast);
    }

    private Stream<Prop> propsWithVariant() {
        return props().filter(prop -> prop.getVariant() != null);
    }

    /** 저장된 이름은 "{uuid}{원본이름}" 이라 뒤쪽만 본다. */
    private static String fileName(final Asset asset) {
        return asset.getFileName().substring(36);
    }
}
