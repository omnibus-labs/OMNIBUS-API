package umonaz.omnibus.seed;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.decoration.domain.model.DoorDecoration;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Interior;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.seed.resource.ResourceScanner;
import umonaz.omnibus.seed.resource.SeedResource;
import umonaz.omnibus.seed.spec.ResourceSpec;
import umonaz.omnibus.seed.spec.ResourceSpecLoader;
import umonaz.omnibus.seed.spec.SeedEntityFactory;
import umonaz.omnibus.seed.util.SeedId;

/**
 * 리팩터링 전 시드가 심던 것이 하나도 빠지지 않았는지 못 박는다.
 *
 * <p>아래 목록은 예전 {@code ImageDescriptor} 와 {@code *Template} enum 에 적혀 있던 것을 그대로 옮긴 것이다. 명세에서 한 줄이 빠지거나 폴더에서
 * 이미지가 사라지면 여기서 걸린다.
 *
 * <p>리소스를 새로 추가할 때는 이 목록에도 추가한다. 실수로 지운 것과 일부러 넣은 것을 구별하기 위한 장치다.
 */
class SeedInventoryTest {

    /** 예전 ImageDescriptor 의 전체 항목. */
    private static final List<String> IMAGES = List.of(
            "door_green.png",
            "door_purple.png",
            "door_wood.png",
            "handle_0.png",
            "handle_0_green.png",
            "handle_0_purple.png",
            "handle_0_wood.png",
            "handle_1.png",
            "handle_1_green.png",
            "handle_1_purple.png",
            "handle_1_wood.png",
            "handle_2.png",
            "handle_2_green.png",
            "handle_2_purple.png",
            "handle_2_wood.png",
            "handle_3.png",
            "handle_3_green.png",
            "handle_3_purple.png",
            "handle_3_wood.png",
            "sign_0.png",
            "sign_1.png",
            "sign_2.png",
            "room_background.png",
            "room_background_blue.png",
            "room_background_orange.png",
            "wall_0.png",
            "floor_0.png",
            "book_0.png",
            "book_shelf_0.png",
            "book_shelf_beige.png",
            "book_shelf_brown.png",
            "book_shelf_white.png",
            "clock_0.png",
            "clock_mint.png",
            "desk_chair_0.png",
            "desk_chair_beige.png",
            "desk_chair_brown.png",
            "desk_chair_white.png",
            "floor_lamp_0.png",
            "floor_lamp_beige.png",
            "floor_lamp_white.png",
            "lamp_0.png",
            "rug_0.png",
            "rug_brown.png",
            "flyer_0.png",
            "flyer_1.png");

    private final ResourceSpec spec = new ResourceSpecLoader(new ClassPathResource("seed/resources.yml")).load();

    private final List<SeedResource> resources = new ResourceScanner("http://localhost/api/asset/").scan(spec);

    private final SeedEntityFactory.SeedEntities entities = new SeedEntityFactory().create(spec, assetsByFileName());

    @Test
    @DisplayName("예전에 심던 이미지가 전부 그대로 있다 — 하나도 빠지지 않았고 몰래 늘지도 않았다")
    void scan_findsExactlyTheImagesTheOldSeedKnew() {
        assertThat(resources).extracting(SeedResource::fileName).containsExactlyInAnyOrderElementsOf(IMAGES);
    }

    @Test
    @DisplayName("문 장식 10개가 예전 PaintTemplate / HandleTemplate / SignTemplate 그대로다")
    void create_buildsEveryDoorDecorationTheOldTemplatesHad() {
        assertThat(names(entities.decorations(), Paint.class)).containsExactlyInAnyOrder("퍼플 도어", "그린 도어", "우드 도어");

        assertThat(names(entities.decorations(), Handle.class))
                .containsExactlyInAnyOrder("클래식 손잡이", "모던바 손잡이", "작은 손잡이", "장식 손잡이");

        assertThat(names(entities.decorations(), Sign.class)).containsExactlyInAnyOrder("표지판 A", "표지판 B", "표지판 C");

        assertThat(entities.decorations()).hasSize(10);
    }

    @Test
    @DisplayName("손잡이마다 green / purple / wood 변형 3개가 그대로 붙어 총 12개다")
    void create_keepsEveryHandleVariant() {
        List<Handle> handles = entities.decorations().stream()
                .filter(Handle.class::isInstance)
                .map(Handle.class::cast)
                .toList();

        assertThat(handles).allSatisfy(handle -> assertThat(handle.getVariants())
                .extracting("slot")
                .containsExactlyInAnyOrder("green", "purple", "wood"));

        assertThat(handles.stream()
                        .mapToInt(handle -> handle.getVariants().size())
                        .sum())
                .isEqualTo(12);
    }

    @Test
    @DisplayName("인테리어 13개 — 예전 소품 6종에 lamp 가 붙었고, 벽·바닥은 3종씩이다")
    void create_buildsEveryInteriorTheOldTemplatesHad() {
        assertThat(names(entities.interiors(), Wall.class)).containsExactlyInAnyOrder("베이지", "블루", "오렌지");
        assertThat(names(entities.interiors(), Floor.class)).containsExactlyInAnyOrder("무늬 없음", "체크", "줄무늬");

        assertThat(names(entities.interiors(), Prop.class))
                .containsExactlyInAnyOrder(
                        "Address Book", "Desk & Chair", "Book Shelf", "Rug", "Floor Lamp", "Lamp", "Wall Clock");

        assertThat(entities.interiors()).hasSize(13);
    }

    @Test
    @DisplayName("소품 변형 7개와 옵션 17개 — 단색인 book / lamp 도 옵션 1개짜리 변형을 가진다")
    void create_keepsEveryInteriorVariantAndOption() {
        Map<String, List<String>> optionsByProp = entities.interiors().stream()
                .filter(Prop.class::isInstance)
                .map(Prop.class::cast)
                .filter(prop -> prop.getVariant() != null)
                .collect(Collectors.toMap(Prop::getName, prop -> prop.getVariant().getOptions().stream()
                        .map(option -> option.getName())
                        .sorted()
                        .toList()));

        assertThat(optionsByProp)
                .containsOnlyKeys(
                        "Address Book", "Desk & Chair", "Book Shelf", "Rug", "Floor Lamp", "Lamp", "Wall Clock")
                .containsEntry("Address Book", List.of("DEFAULT"))
                .containsEntry("Lamp", List.of("DEFAULT"))
                .containsEntry("Desk & Chair", List.of("BEIGE", "BROWN", "DEFAULT", "WHITE"))
                .containsEntry("Book Shelf", List.of("BEIGE", "BROWN", "DEFAULT", "WHITE"))
                .containsEntry("Rug", List.of("BROWN", "DEFAULT"))
                .containsEntry("Floor Lamp", List.of("BEIGE", "DEFAULT", "WHITE"))
                .containsEntry("Wall Clock", List.of("DEFAULT", "MINT"));

        assertThat(optionsByProp.values().stream().mapToInt(List::size).sum()).isEqualTo(17);
    }

    @Test
    @DisplayName("전단지 이미지 2종이 카탈로그로 들어간다 — 캠페인 없이, 가중치는 균등이다")
    void create_buildsFlyerCatalog() {
        assertThat(entities.adImages()).hasSize(2);

        assertThat(entities.adImages()).allSatisfy(adImage -> {
            assertThat(adImage.getCampaign()).isNull();
            assertThat(adImage.getActive()).isTrue();
            assertThat(adImage.getWeight()).isEqualTo(1);
        });

        assertThat(entities.adImages())
                .extracting(adImage -> adImage.getImage().getId())
                .containsExactlyInAnyOrder(
                        SeedId.of(SeedId.ASSET, "flyer_0.png"), SeedId.of(SeedId.ASSET, "flyer_1.png"));
    }

    @Test
    @DisplayName("엔티티가 붙지 않는 이미지도 asset 으로는 전부 등록된다 — 이제 wall_0 뿐이다")
    void scan_registersImagesWithoutDomainEntities() {
        List<String> withoutEntity = List.of("wall_0.png");

        assertThat(ResourceSpecLoader.referencedImages(spec)).doesNotContainAnyElementsOf(withoutEntity);
        assertThat(resources).extracting(SeedResource::fileName).containsAll(withoutEntity);
    }

    private Map<String, Asset> assetsByFileName() {
        return resources.stream().collect(Collectors.toMap(SeedResource::fileName, SeedResource::asset));
    }

    private static List<String> names(final List<? extends Object> entities, final Class<?> type) {
        return entities.stream()
                .filter(type::isInstance)
                .map(entity -> entity instanceof DoorDecoration decoration
                        ? decoration.getName()
                        : ((Interior) entity).getName())
                .toList();
    }
}
