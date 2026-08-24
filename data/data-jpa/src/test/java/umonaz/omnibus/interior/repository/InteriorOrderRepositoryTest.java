package umonaz.omnibus.interior.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.interior.rdb.entity.variant.InteriorVariant;
import umonaz.omnibus.interior.rdb.entity.variant.Option;

/**
 * 꾸미기 카탈로그 조회가 늘 같은 순서로 나오는지 확인한다.
 *
 * <p>앱은 배열 위치로 벽 테마와 색을 고른다. 정렬 기준이 없던 시절에는 반환 순서가 데이터베이스 사정을 따라가, 벽 탭이 오렌지 -> 베이지 -> 블루 로 뜨고 팔레트에서 고른
 * 색과 다른 이미지가 칠해졌다.
 *
 * <p>그래서 저장 순서를 일부러 뒤집어 넣고, 조회 결과가 그래도 노출 순서대로 나오는지 본다.
 */
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("InteriorRepository — 꾸미기 탭 노출 순서")
class InteriorOrderRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private InteriorRepository interiorRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        // 노출 순서와 반대로 저장한다. 저장 순서가 그대로 나오면 정렬이 걸리지 않은 것이다.
        persistWall("오렌지", 2);
        persistWall("블루", 1);
        persistWall("베이지", 0);

        persistPropWithPalette("Book Shelf", 1, List.of("#FFF1DA", "#FAFAFA", "#363636", "#CE9B63"));
        persistPropWithPalette("Address Book", 0, List.of("#EF4546"));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("벽 목록이 저장 순서가 아니라 노출 순서대로 나온다")
    void findAll_ordersWallsByDisplayOrder() {
        assertThat(namesOf(Wall.class)).containsExactly("베이지", "블루", "오렌지");
    }

    @Test
    @DisplayName("소품 목록이 저장 순서가 아니라 노출 순서대로 나온다")
    void findAll_ordersPropsByDisplayOrder() {
        assertThat(namesOf(Prop.class)).containsExactly("Address Book", "Book Shelf");
    }

    @Test
    @DisplayName("색상 팔레트도 저장 순서가 아니라 colorIndex 순으로 나온다")
    void findAll_ordersVariantOptionsBySortOrder() {
        Prop bookShelf = interiorRepository.findAll().stream()
                .filter(Prop.class::isInstance)
                .map(Prop.class::cast)
                .filter(prop -> "Book Shelf".equals(prop.getName()))
                .findFirst()
                .orElseThrow();

        assertThat(bookShelf.getVariant().getOptions())
                .extracting(Option::getSwatchColor)
                .containsExactly("#CE9B63", "#363636", "#FAFAFA", "#FFF1DA");
    }

    @Test
    @DisplayName("아이디로 골라 담아도 노출 순서를 지킨다 — 내 방 복원 경로")
    void findByIdIn_ordersByDisplayOrder() {
        List<Interior> walls = interiorRepository.findAll().stream()
                .filter(Wall.class::isInstance)
                .toList();

        assertThat(interiorRepository.findByIdIn(
                        walls.stream().map(Interior::getId).toList()))
                .extracting(Interior::getName)
                .containsExactly("베이지", "블루", "오렌지");
    }

    /** 벽·바닥·소품은 한 테이블이라 갈래를 넘나드는 순서는 의미가 없다. 응답도 갈래별 배열로 나눠 담는다. */
    private List<String> namesOf(final Class<? extends Interior> type) {
        return interiorRepository.findAll().stream()
                .filter(type::isInstance)
                .map(Interior::getName)
                .toList();
    }

    private void persistWall(final String name, final int displayOrder) {
        entityManager.persist(Wall.builder()
                .name(name)
                .image(persistAsset(name))
                .isPaid(false)
                .price(0)
                .displayOrder(displayOrder)
                .aspectRatio(0.8516)
                .build());
    }

    /** 팔레트도 노출 순서와 반대로 붙인다. */
    private void persistPropWithPalette(final String name, final int displayOrder, final List<String> swatches) {
        InteriorVariant variant = entityManager.persist(InteriorVariant.builder()
                .type("color")
                .defaultOptionName("DEFAULT")
                .build());

        Prop prop = Prop.builder()
                .name(name)
                .image(persistAsset(name))
                .isPaid(false)
                .price(0)
                .displayOrder(displayOrder)
                .width(0.2)
                .aspectRatio(0.7833)
                .layerOrder(1)
                .build();

        prop.assignInteriorVariant(variant);
        entityManager.persist(prop);

        for (int index = 0; index < swatches.size(); index++) {
            Option option = Option.builder()
                    .name(swatches.get(index))
                    .swatchColor(swatches.get(index))
                    .sortOrder(swatches.size() - 1 - index)
                    .isPaid(false)
                    .price(0)
                    .build();

            option.setOptionId(variant, persistAsset(name + swatches.get(index)));
            entityManager.persist(option);
        }
    }

    private Asset persistAsset(final String name) {
        return entityManager.persist(Asset.builder()
                .contentType("image/png")
                .assetType(AssetType.STATIC_ROOM_ITEMS)
                .fileName(name + ".png")
                .encryptFileName(name + "-encrypted")
                .fullURI("http://localhost/api/asset/" + name + ".png")
                .build());
    }
}
