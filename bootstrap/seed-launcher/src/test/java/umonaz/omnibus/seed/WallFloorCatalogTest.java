package umonaz.omnibus.seed;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.interior.rdb.core.constant.FloorType;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.seed.resource.ResourceScanner;
import umonaz.omnibus.seed.resource.SeedResource;
import umonaz.omnibus.seed.spec.ResourceSpec;
import umonaz.omnibus.seed.spec.ResourceSpecLoader;
import umonaz.omnibus.seed.spec.SeedEntityFactory;

/**
 * MY ROOM 꾸미기 카탈로그가 앱과 약속한 값 그대로인지 확인한다.
 *
 * <p>벽은 테마 3색이고, 방 배경 이미지를 물고 있어야 한다. 바닥은 무늬 3종이고, 앱이 로컬에서 그릴 수 있게 종류만 내려주면 된다.
 *
 * <p>벽 이미지가 표지판 이미지로 연결됐던 사고가 있었다. 종류가 다른 이미지가 벽에 붙는 일이 다시 없도록 파일 이름까지 못 박는다.
 */
class WallFloorCatalogTest {

    private final ResourceSpec spec = new ResourceSpecLoader(new ClassPathResource("seed/resources.yml")).load();

    private final List<SeedResource> resources = new ResourceScanner("http://localhost/api/asset/").scan(spec);

    private final SeedEntityFactory.SeedEntities entities = new SeedEntityFactory()
            .create(spec, resources.stream().collect(Collectors.toMap(SeedResource::fileName, SeedResource::asset)));

    @Test
    @DisplayName("벽 3종이 테마 순서대로 자기 방 배경을 물고 있다")
    void walls_carryTheirOwnRoomBackground() {
        assertThat(imagesByName(Wall.class))
                .containsExactlyInAnyOrderEntriesOf(Map.of(
                        "베이지", "room_background.png",
                        "블루", "room_background_blue.png",
                        "오렌지", "room_background_orange.png"));
    }

    @Test
    @DisplayName("벽 이미지에 표지판·손잡이 같은 다른 갈래의 이미지가 섞이지 않는다")
    void walls_neverPointAtAnotherKindOfImage() {
        assertThat(imagesByName(Wall.class).values())
                .allSatisfy(fileName -> assertThat(fileName).startsWith("room_background"));
    }

    @Test
    @DisplayName("벽마다 앱 wallIndex 와 같은 themeIndex 가 실린다")
    void walls_carryThemeIndex() {
        Map<String, Double> themeIndexByName = walls().collect(Collectors.toMap(
                Interior::getName, wall -> wall.getUiProperties().get("themeIndex")));

        assertThat(themeIndexByName).containsExactlyInAnyOrderEntriesOf(Map.of("베이지", 0.0, "블루", 1.0, "오렌지", 2.0));
    }

    @Test
    @DisplayName("벽 그라디언트가 앱 썸네일 색과 같다 — placeholder 가 남아 있지 않다")
    void walls_carryRealGradientColors() {
        Map<String, List<String>> colorsByName = walls().collect(Collectors.toMap(
                Interior::getName, wall -> wall.getGradient().getColors()));

        assertThat(colorsByName)
                .containsEntry("베이지", List.of("#FAF8EC", "#A8A69A"))
                .containsEntry("블루", List.of("#DBE2FF", "#9CABEF"))
                .containsEntry("오렌지", List.of("#FFD8B5", "#FF9F4B"));

        assertThat(colorsByName.values())
                .allSatisfy(colors -> assertThat(colors).doesNotContain("#XXXXXX"));
    }

    @Test
    @DisplayName("벽 그라디언트는 위에서 아래로 흐른다")
    void walls_gradientRunsTopToBottom() {
        assertThat(walls()).allSatisfy(wall -> {
            assertThat(wall.getGradient().getBegin().getDx()).isZero();
            assertThat(wall.getGradient().getBegin().getDy()).isZero();
            assertThat(wall.getGradient().getEnd().getDx()).isZero();
            assertThat(wall.getGradient().getEnd().getDy()).isEqualTo(1.0);
            assertThat(wall.getGradient().getStops()).containsExactly("0.0", "1.0");
        });
    }

    @Test
    @DisplayName("바닥 3종의 무늬 종류와 floorPatternIndex 가 1:1 로 맞는다")
    void floors_patternIndexMatchesFloorType() {
        Map<String, Floor> byName = floors().collect(Collectors.toMap(Interior::getName, floor -> floor));

        assertThat(byName).containsOnlyKeys("무늬 없음", "체크", "줄무늬");

        assertPattern(byName.get("무늬 없음"), FloorType.NONE, 0, "none");
        assertPattern(byName.get("체크"), FloorType.CHECK, 1, "check");
        assertPattern(byName.get("줄무늬"), FloorType.STRIPE, 2, "stripe");
    }

    @Test
    @DisplayName("바닥 무늬가 더는 정수 patternType 으로 나가지 않는다 — 0 이 체크로 읽히던 혼동 제거")
    void floors_dropNumericPatternType() {
        assertThat(floors()).allSatisfy(floor -> assertThat(floor.getPattern().get("patternType"))
                .isInstanceOf(String.class));
    }

    @Test
    @DisplayName("벽 탭이 베이지 -> 블루 -> 오렌지 순으로 늘어선다")
    void walls_carryTheTabOrderPlanningAskedFor() {
        assertThat(walls().sorted(Comparator.comparing(Interior::getDisplayOrder))
                        .map(Interior::getName))
                .containsExactly("베이지", "블루", "오렌지");
    }

    @Test
    @DisplayName("바닥 탭이 무늬 없음 -> 체크 -> 줄무늬 순으로 늘어선다")
    void floors_carryTheTabOrderPlanningAskedFor() {
        assertThat(floors().sorted(Comparator.comparing(Interior::getDisplayOrder))
                        .map(Interior::getName))
                .containsExactly("무늬 없음", "체크", "줄무늬");
    }

    @Test
    @DisplayName("이미 사용자 방이 참조 중인 벽·바닥 행은 같은 기본키를 유지한다")
    void existingRowsKeepTheirId() {
        assertThat(spec.walls()).anySatisfy(wall -> assertThat(wall.key()).isEqualTo("WALL_0"));
        assertThat(spec.floors()).anySatisfy(floor -> assertThat(floor.key()).isEqualTo("FLOOR_0"));
    }

    private static void assertPattern(
            final Floor floor, final FloorType type, final int patternIndex, final String patternType) {

        assertThat(floor.getFloorType()).isEqualTo(type);
        assertThat(floor.getPattern())
                .containsEntry("floorPatternIndex", patternIndex)
                .containsEntry("patternType", patternType);
    }

    private java.util.stream.Stream<Wall> walls() {
        return entities.interiors().stream().filter(Wall.class::isInstance).map(Wall.class::cast);
    }

    private java.util.stream.Stream<Floor> floors() {
        return entities.interiors().stream().filter(Floor.class::isInstance).map(Floor.class::cast);
    }

    private Map<String, String> imagesByName(final Class<? extends Interior> type) {
        return entities.interiors().stream()
                .filter(type::isInstance)
                .collect(Collectors.toMap(Interior::getName, interior -> fileName(interior.getImage())));
    }

    /** 저장된 이름은 "{uuid}{원본이름}" 이라 뒤쪽만 본다. */
    private static String fileName(final Asset asset) {
        return asset.getFileName().substring(36);
    }
}
