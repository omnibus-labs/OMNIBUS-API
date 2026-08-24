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
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.seed.resource.ResourceScanner;
import umonaz.omnibus.seed.resource.SeedResource;
import umonaz.omnibus.seed.spec.ResourceSpec;
import umonaz.omnibus.seed.spec.ResourceSpecLoader;
import umonaz.omnibus.seed.spec.SeedEntityFactory;

/**
 * 문 꾸미기 손잡이 카탈로그가 기획 에셋과 붙어 있는지 확인한다.
 *
 * <p>손잡이 하나가 자기 이미지, 자기 크기, 자기 색상 변형을 들고 있어야 한다. 큰 손잡이 자리에 작은 손잡이 이미지가 들어가 앱에서 다른 손잡이가 보이던 사고가 있었다.
 *
 * <p>기준값은 기획 스펙이다. handle_0 은 큰 손잡이(0.2187), handle_2 는 작은 손잡이(0.0933).
 */
class HandleCatalogTest {

    private final ResourceSpec spec = new ResourceSpecLoader(new ClassPathResource("seed/resources.yml")).load();

    private final List<SeedResource> resources = new ResourceScanner("http://localhost/api/asset/").scan(spec);

    private final SeedEntityFactory.SeedEntities entities = new SeedEntityFactory()
            .create(spec, resources.stream().collect(Collectors.toMap(SeedResource::fileName, SeedResource::asset)));

    @Test
    @DisplayName("손잡이마다 이름과 이미지가 기획대로 짝지어져 있다")
    void handles_pairNameWithItsOwnImage() {
        assertThat(imagesByName())
                .containsExactlyInAnyOrderEntriesOf(Map.of(
                        "클래식 손잡이", "handle_0.png",
                        "모던바 손잡이", "handle_1.png",
                        "작은 손잡이", "handle_2.png",
                        "장식 손잡이", "handle_3.png"));
    }

    @Test
    @DisplayName("큰 손잡이와 작은 손잡이의 폭이 뒤바뀌지 않았다")
    void handles_carryTheirOwnWidth() {
        Map<String, Double> widthByName = handles().collect(Collectors.toMap(Handle::getName, handle -> handle.getSize()
                .get("width")));

        assertThat(widthByName)
                .containsEntry("클래식 손잡이", 0.2187)
                .containsEntry("모던바 손잡이", 0.1983)
                .containsEntry("작은 손잡이", 0.0933)
                .containsEntry("장식 손잡이", 0.2128);

        assertThat(widthByName.get("클래식 손잡이")).isGreaterThan(widthByName.get("작은 손잡이"));
    }

    @Test
    @DisplayName("색상 변형이 자기 손잡이 번호의 이미지를 쓴다 — handle_0 변형에 handle_2 이미지가 섞이지 않는다")
    void handles_variantsStayWithinTheirOwnFamily() {
        assertThat(handles()).allSatisfy(handle -> {
            String family = fileName(handle.getImage()).replace(".png", "");

            assertThat(handle.getVariants())
                    .extracting(variant -> fileName(variant.getImage()))
                    .allSatisfy(image -> assertThat(image).startsWith(family + "_"));
        });
    }

    @Test
    @DisplayName("변형 이미지 이름이 자기 slot 색과 일치한다")
    void handles_variantImageMatchesItsSlot() {
        assertThat(handles()).allSatisfy(handle -> assertThat(handle.getVariants())
                .allSatisfy(variant ->
                        assertThat(fileName(variant.getImage())).endsWith("_" + variant.getSlot() + ".png")));
    }

    @Test
    @DisplayName("꾸미기 탭 노출 순서가 손잡이마다 하나씩 정해져 있다")
    void handles_carryDistinctSortOrder() {
        assertThat(handles())
                .extracting(handle -> handle.getUiProperties().get("sortOrder"))
                .containsExactlyInAnyOrder(0.0, 1.0, 2.0, 3.0);
    }

    @Test
    @DisplayName("손잡이 위치가 기획값 그대로다")
    void handles_carryTheirOwnPosition() {
        Map<String, Double> dyByName = handles()
                .collect(Collectors.toMap(
                        Handle::getName, handle -> handle.getPosition().getDy()));

        assertThat(dyByName)
                .containsEntry("클래식 손잡이", 0.508)
                .containsEntry("모던바 손잡이", 0.512)
                .containsEntry("작은 손잡이", 0.51)
                .containsEntry("장식 손잡이", 0.428);
    }

    private Stream<Handle> handles() {
        return entities.decorations().stream().filter(Handle.class::isInstance).map(Handle.class::cast);
    }

    private Map<String, String> imagesByName() {
        return handles().collect(Collectors.toMap(Handle::getName, handle -> fileName(handle.getImage())));
    }

    /** 저장된 이름은 "{uuid}{원본이름}" 이라 뒤쪽만 본다. */
    private static String fileName(final Asset asset) {
        return asset.getFileName().substring(36);
    }
}
