package umonaz.omnibus.seed.step;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import umonaz.omnibus.seed.common.config.ObjectMapperConfig;
import umonaz.omnibus.seed.repository.impl.AdSeedRepository;
import umonaz.omnibus.seed.repository.impl.AssetProvisioningRepository;
import umonaz.omnibus.seed.repository.impl.DoorDecorationSeedRepository;
import umonaz.omnibus.seed.repository.impl.InteriorSeedRepository;
import umonaz.omnibus.seed.resource.ResourceScanner;
import umonaz.omnibus.seed.resource.SeedResource;
import umonaz.omnibus.seed.spec.ResourceSpec;
import umonaz.omnibus.seed.spec.ResourceSpecLoader;
import umonaz.omnibus.seed.spec.SeedEntityFactory;

/**
 * 시드를 실제 데이터베이스에 두 번 돌려, 두 번째에는 아무것도 늘지 않는다는 것을 확인한다.
 *
 * <p>@JdbcTest 가 테스트마다 롤백해 주므로 각 검증은 빈 데이터베이스에서 시작한다.
 *
 * <p>설정을 파일이 아니라 여기에 둔다. application.yml 은 비밀값 때문에 .gitignore 에 걸려 있어, 파일로 두면 이 테스트가 내 PC 에서만 돌게 된다.
 */
@JdbcTest
@TestPropertySource(
        properties = {
            // 운영 마이그레이션은 MySQL 전용 DDL 이라 H2 에서 돌지 않는다. 테스트 스키마는 schema.sql 로 만든다.
            "spring.flyway.enabled=false",
            "spring.datasource.driver-class-name=org.h2.Driver",
            // CASE_INSENSITIVE_IDENTIFIERS 를 켜야 MySQL 처럼 CREATED_AT 과 created_at 을 같은 컬럼으로 본다.
            "spring.datasource.url=jdbc:h2:mem:seedtest;MODE=MySQL;DB_CLOSE_DELAY=-1;CASE_INSENSITIVE_IDENTIFIERS=TRUE",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.sql.init.mode=always",
            "spring.sql.init.schema-locations=classpath:schema.sql",
            "asset.full-url=http://localhost:8808/api/asset/",
            "logging.level.root=WARN"
        })
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({
    AssetProvisioningRepository.class,
    AdSeedRepository.class,
    DoorDecorationSeedRepository.class,
    InteriorSeedRepository.class,
    SeedEntityFactory.class,
    DatabaseProvisioner.class,
    ObjectMapperConfig.class
})
class DatabaseProvisionerTest {

    @Autowired
    private DatabaseProvisioner databaseProvisioner;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private final ResourceSpec spec = new ResourceSpecLoader(new ClassPathResource("seed/resources.yml")).load();

    private final List<SeedResource> resources = new ResourceScanner("http://localhost:8808/api/asset/").scan(spec);

    @Test
    @DisplayName("첫 실행에서 명세와 이미지가 모두 반영된다")
    void execute_firstRun_insertsEverything() {
        Map<String, Integer> inserted = databaseProvisioner.execute(spec, resources);

        assertThat(inserted).containsEntry("asset", resources.size());
        // 페인트 3 + 손잡이 4 + 표지판 3
        assertThat(inserted).containsEntry("door_decoration", 10);
        // 손잡이 4개 x 변형 3개
        assertThat(inserted).containsEntry("handle_variant", 12);
        // 방벽 3 + 방바닥 3 + 소품 7
        assertThat(inserted).containsEntry("interior", 13);
        // 소품마다 색상 변형 하나
        assertThat(inserted).containsEntry("interior_variant", 7);
        // 1 + 4 + 4 + 2 + 3 + 1 + 2
        assertThat(inserted).containsEntry("interior_variant_option", 17);
    }

    @Test
    @DisplayName("같은 시드를 두 번 돌려도 행이 늘지 않는다 — 리소스 중복 방지")
    void execute_runTwice_insertsNothingTheSecondTime() {
        databaseProvisioner.execute(spec, resources);
        Map<Object, Object> before = rowCounts();

        Map<String, Integer> secondRun = databaseProvisioner.execute(spec, resources);

        assertThat(secondRun.values()).allMatch(count -> count == 0);
        assertThat(rowCounts()).isEqualTo(before);
    }

    @Test
    @DisplayName("리소스를 새로 추가하면 그것만 들어간다 — 최신 리소스 자동 적용")
    void execute_newResourceAdded_insertsOnlyTheNewOne() {
        // 표지판 하나와 그 이미지를 뺀 상태로 먼저 시드를 돌린다.
        ResourceSpec.SignSpec newSign = spec.signs().getLast();
        ResourceSpec partialSpec = new ResourceSpec(
                spec.paints(),
                spec.handles(),
                spec.signs().subList(0, spec.signs().size() - 1),
                spec.walls(),
                spec.floors(),
                spec.props(),
                spec.flyers());
        List<SeedResource> partialResources = resources.stream()
                .filter(resource -> !resource.fileName().equals(newSign.image()))
                .toList();

        databaseProvisioner.execute(partialSpec, partialResources);
        Map<Object, Object> before = rowCounts();

        // 이제 표지판과 이미지를 추가한 상태로 다시 돌린다.
        Map<String, Integer> secondRun = databaseProvisioner.execute(spec, resources);

        assertThat(secondRun).containsEntry("asset", 1).containsEntry("door_decoration", 1);
        assertThat(secondRun)
                .containsEntry("handle_variant", 0)
                .containsEntry("interior", 0)
                .containsEntry("interior_variant", 0)
                .containsEntry("interior_variant_option", 0);

        assertThat(count("asset")).isEqualTo((long) before.get("asset") + 1);
        assertThat(count("door_decoration")).isEqualTo((long) before.get("door_decoration") + 1);
    }

    @Test
    @DisplayName("명세를 고치면 이미 들어간 행이 새 값으로 덮인다 — 행이 늘지 않는다")
    void execute_existingRowIsUpdatedToMatchSpec() {
        databaseProvisioner.execute(spec, resources);

        // 예전 시드가 남긴 낡은 벽 행을 흉내낸다. 이름도 색도 틀렸고 이미지도 다른 갈래를 가리킨다.
        jdbcTemplate.update(
                """
                UPDATE interior SET name = 'string', colors = '["#XXXXXX","#XXXXXX"]',
                       image_id = (SELECT asset_id FROM asset WHERE file_name LIKE '%sign_0.png')
                WHERE name = '베이지'
                """);
        Map<Object, Object> before = rowCounts();

        Map<String, Integer> rerun = databaseProvisioner.execute(spec, resources);

        assertThat(rerun.values()).allMatch(count -> count == 0);
        assertThat(rowCounts()).isEqualTo(before);

        assertThat(readList(
                        jdbcTemplate.queryForObject("SELECT colors FROM interior WHERE name = ?", String.class, "베이지")))
                .containsExactly("#FAF8EC", "#A8A69A");
        assertThat(jdbcTemplate.queryForObject(
                        """
                        SELECT a.file_name FROM interior i JOIN asset a ON i.image_id = a.asset_id
                        WHERE i.name = ?
                        """,
                        String.class,
                        "베이지"))
                .endsWith("room_background.png");
    }

    @Test
    @DisplayName("저장된 값이 명세와 일치한다 — JSON 컬럼과 외래키까지")
    void execute_persistsSpecValues() {
        databaseProvisioner.execute(spec, resources);

        assertThat(jdbcTemplate.queryForObject(
                        "SELECT handle_color_name FROM door_decoration WHERE name = ?", String.class, "퍼플 도어"))
                .isEqualTo("purple");
        assertThat(jdbcTemplate.queryForObject(
                        "SELECT price FROM door_decoration WHERE name = ?", Integer.class, "퍼플 도어"))
                .isZero();
        assertThat(readList(jdbcTemplate.queryForObject(
                        "SELECT colors FROM door_decoration WHERE name = ?", String.class, "퍼플 도어")))
                .containsExactly("#FFFFFFFF", "#FFE7EAFE", "#FFD9F3F2");

        Long linkedVariants = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM handle_variant hv
                JOIN door_decoration d ON d.door_element_id = hv.handle_id
                WHERE d.name = ?
                """,
                Long.class,
                "클래식 손잡이");
        assertThat(linkedVariants).isEqualTo(3L);
    }

    @Test
    @DisplayName("꾸미기 탭 순서가 명세에 적은 순서 그대로 저장된다")
    void execute_persistsTheTabOrderFromTheSpec() {
        databaseProvisioner.execute(spec, resources);

        assertThat(namesInDisplayOrder("wall")).containsExactly("베이지", "블루", "오렌지");
        assertThat(namesInDisplayOrder("floor")).containsExactly("무늬 없음", "체크", "줄무늬");
        assertThat(namesInDisplayOrder("prop"))
                .containsExactly(
                        "Address Book", "Desk & Chair", "Book Shelf", "Rug", "Floor Lamp", "Lamp", "Wall Clock");
    }

    @Test
    @DisplayName("색상칩과 팔레트 순서가 저장된다 — 앱이 이미지를 크롭하지 않아도 된다")
    void execute_persistsSwatchColorsInPlanningOrder() {
        databaseProvisioner.execute(spec, resources);

        assertThat(swatchesOf("Book Shelf")).containsExactly("#CE9B63", "#363636", "#FAFAFA", "#FFF1DA");
        assertThat(swatchesOf("Wall Clock")).containsExactly("#CEE5D0", "#363636");
        assertThat(swatchesOf("Lamp")).containsExactly("#7F8C8D");
    }

    @Test
    @DisplayName("팔레트 첫 자리에 기본 옵션이 저장된다 — 탭 썸네일과 방에 놓이는 색이 같아야 한다")
    void execute_persistsTheDefaultOptionAtTheFrontOfThePalette() {
        databaseProvisioner.execute(spec, resources);

        assertThat(firstPaletteOptionOf("Desk & Chair")).isEqualTo("BROWN");
        assertThat(firstPaletteOptionOf("Book Shelf")).isEqualTo("BROWN");
        assertThat(firstPaletteOptionOf("Wall Clock")).isEqualTo("MINT");

        assertThat(
                        jdbcTemplate.queryForList(
                                """
                        SELECT v.variant_default_option_name
                          FROM interior i
                          JOIN interior_variant v ON v.interior_variant_id = i.interior_variant_id
                          JOIN interior_variant_option o ON o.interior_variant_id = v.interior_variant_id
                         WHERE i.INTERIOR_TYPE = 'prop'
                           AND o.option_sort_order = 0
                           AND o.option_name <> v.variant_default_option_name
                        """))
                .isEmpty();
    }

    /**
     * 소품 행이 들고 있는 그림이 팔레트 첫 색의 그림과 같은지 본다.
     *
     * <p>탭 썸네일과 방 응답의 {@code imageUrl} 은 이 컬럼 하나에서 나온다. 이름만 맞추고 그림을 옮기지 않으면 팔레트는 갈색이 첫 자리인데 썸네일은
     * 검정으로 남는다. 실제로 그 상태였다.
     */
    @Test
    @DisplayName("소품 대표 이미지가 팔레트 첫 색의 그림으로 저장된다 — 썸네일과 팔레트가 같은 색을 가리킨다")
    void execute_persistsThePropImageOfTheFirstPaletteColor() {
        databaseProvisioner.execute(spec, resources);

        assertThat(
                        jdbcTemplate.queryForList(
                                """
                        SELECT i.name
                          FROM interior i
                          JOIN interior_variant_option o ON o.interior_variant_id = i.interior_variant_id
                         WHERE i.INTERIOR_TYPE = 'prop'
                           AND o.option_sort_order = 0
                           AND o.image_id <> i.image_id
                        """))
                .isEmpty();
    }

    /** 팔레트 첫 자리(colorIndex 0)에 놓인 옵션 이름. */
    private String firstPaletteOptionOf(final String propName) {
        return jdbcTemplate.queryForObject(
                """
                SELECT o.option_name
                  FROM interior i
                  JOIN interior_variant_option o ON o.interior_variant_id = i.interior_variant_id
                 WHERE i.name = ? AND o.option_sort_order = 0
                """,
                String.class,
                propName);
    }

    @Test
    @DisplayName("book_shelf 크기가 앱 로컬 에셋과 같은 값으로 저장된다")
    void execute_persistsCorrectedBookShelfAspectRatio() {
        databaseProvisioner.execute(spec, resources);

        assertThat(jdbcTemplate.queryForObject(
                        "SELECT prop_aspect_ratio FROM interior WHERE name = ?", Double.class, "Book Shelf"))
                .isEqualTo(0.7833);
    }

    @Test
    @DisplayName("명세에서 이미지를 바꾸면 그 행이 새 이미지로 갈아끼워진다")
    void execute_specImageChanged_swapsTheLinkedAsset() {
        databaseProvisioner.execute(spec, resources);

        assertThat(imageOf("베이지")).endsWith("room_background.png");
        Map<Object, Object> before = rowCounts();

        Map<String, Integer> rerun = databaseProvisioner.execute(withBeigeWallPointingAt("wall_0.png"), resources);

        assertThat(rerun.values()).allMatch(count -> count == 0);
        assertThat(rowCounts()).isEqualTo(before);
        assertThat(imageOf("베이지")).endsWith("wall_0.png");
    }

    @Test
    @DisplayName("명세에서 이름과 가격을 바꾸면 그대로 덮인다")
    void execute_specValuesChanged_overwriteTheRow() {
        databaseProvisioner.execute(spec, resources);

        ResourceSpec.WallSpec beige = beigeWall();
        ResourceSpec renamed = replaceBeigeWall(new ResourceSpec.WallSpec(
                beige.key(),
                beige.image(),
                "베이지 리뉴얼",
                beige.aspectRatio(),
                beige.gradient(),
                beige.uiProperties(),
                true,
                500));

        databaseProvisioner.execute(renamed, resources);

        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM interior WHERE name = ?", Long.class, "베이지"))
                .isZero();
        assertThat(jdbcTemplate.queryForObject("SELECT price FROM interior WHERE name = ?", Integer.class, "베이지 리뉴얼"))
                .isEqualTo(500);
    }

    private ResourceSpec withBeigeWallPointingAt(final String image) {
        ResourceSpec.WallSpec beige = beigeWall();
        return replaceBeigeWall(new ResourceSpec.WallSpec(
                beige.key(),
                image,
                beige.name(),
                beige.aspectRatio(),
                beige.gradient(),
                beige.uiProperties(),
                beige.isPaid(),
                beige.price()));
    }

    private ResourceSpec.WallSpec beigeWall() {
        return spec.walls().stream()
                .filter(wall -> "베이지".equals(wall.name()))
                .findFirst()
                .orElseThrow();
    }

    private ResourceSpec replaceBeigeWall(final ResourceSpec.WallSpec replacement) {
        List<ResourceSpec.WallSpec> walls = spec.walls().stream()
                .map(wall -> "베이지".equals(wall.name()) ? replacement : wall)
                .toList();

        return new ResourceSpec(
                spec.paints(), spec.handles(), spec.signs(), walls, spec.floors(), spec.props(), spec.flyers());
    }

    private String imageOf(final String interiorName) {
        return jdbcTemplate.queryForObject(
                """
                SELECT a.file_name FROM interior i JOIN asset a ON i.image_id = a.asset_id
                WHERE i.name = ?
                """,
                String.class,
                interiorName);
    }

    private List<String> readList(final Object json) {
        try {
            return objectMapper.readValue(
                    String.valueOf(json), new com.fasterxml.jackson.core.type.TypeReference<>() {});
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private List<String> namesInDisplayOrder(final String interiorType) {
        return jdbcTemplate.queryForList(
                "SELECT name FROM interior WHERE INTERIOR_TYPE = ? ORDER BY display_order", String.class, interiorType);
    }

    private List<String> swatchesOf(final String propName) {
        return jdbcTemplate.queryForList(
                """
                SELECT o.option_swatch_color
                FROM interior_variant_option o
                JOIN interior i ON i.interior_variant_id = o.interior_variant_id
                WHERE i.name = ?
                ORDER BY o.option_sort_order
                """,
                String.class,
                propName);
    }

    private Map<Object, Object> rowCounts() {
        return Map.of(
                "asset", count("asset"),
                "door_decoration", count("door_decoration"),
                "handle_variant", count("handle_variant"),
                "interior", count("interior"),
                "interior_variant", count("interior_variant"),
                "interior_variant_option", count("interior_variant_option"));
    }

    private long count(final String table) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
    }
}
