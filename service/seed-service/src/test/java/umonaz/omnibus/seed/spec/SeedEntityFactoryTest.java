package umonaz.omnibus.seed.spec;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.interior.rdb.entity.Floor;
import umonaz.omnibus.interior.rdb.entity.Prop;
import umonaz.omnibus.interior.rdb.entity.Wall;
import umonaz.omnibus.seed.common.SeedException;
import umonaz.omnibus.seed.resource.ResourceScanner;
import umonaz.omnibus.seed.resource.SeedResource;
import umonaz.omnibus.seed.util.SeedId;

class SeedEntityFactoryTest {

    private final SeedEntityFactory factory = new SeedEntityFactory();

    private final ResourceSpec spec = new ResourceSpecLoader(new ClassPathResource("seed/resources.yml")).load();

    private final Map<String, Asset> assets = new ResourceScanner("http://localhost/api/asset/")
            .scan(spec).stream().collect(Collectors.toMap(SeedResource::fileName, SeedResource::asset));

    @Test
    @DisplayName("명세의 값이 그대로 엔티티에 실린다 — 페인트")
    void create_paint_carriesSpecValues() {
        Paint paint = (Paint) find("퍼플 도어");

        assertThat(paint.getId()).isEqualTo(SeedId.of(SeedId.DOOR_DECORATION, "퍼플_도어"));
        assertThat(paint.getHandleColorName()).isEqualTo("purple");
        assertThat(paint.getGradient().getBegin().getDx()).isEqualTo(-1.0);
        assertThat(paint.getGradient().getColors()).containsExactly("#FFFFFFFF", "#FFE7EAFE", "#FFD9F3F2");
        assertThat(paint.getIsPaid()).isFalse();
        assertThat(paint.getPrice()).isZero();
        assertThat(paint.getImage().getId())
                .isEqualTo(assets.get("door_purple.png").getId());
    }

    @Test
    @DisplayName("손잡이에 변형 3개가 붙고 각 변형이 자기 이미지를 참조한다")
    void create_handle_attachesVariants() {
        Handle handle = (Handle) find("클래식 손잡이");

        assertThat(handle.getVariants()).hasSize(3);
        assertThat(handle.getVariants())
                .extracting(variant -> variant.getImage().getId())
                .containsExactlyInAnyOrder(
                        assets.get("handle_0_green.png").getId(),
                        assets.get("handle_0_purple.png").getId(),
                        assets.get("handle_0_wood.png").getId());
        assertThat(handle.getSize()).containsEntry("width", 0.2187);
    }

    @Test
    @DisplayName("표지판의 크기와 위치가 명세대로 실린다")
    void create_sign_carriesSpecValues() {
        Sign sign = (Sign) find("표지판 A");

        assertThat(sign.getWidth()).isEqualTo(0.2685);
        assertThat(sign.getPosition().getDx()).isEqualTo(0.15);
    }

    @Test
    @DisplayName("방벽과 방바닥이 인테리어로 만들어진다")
    void create_wallAndFloor() {
        assertThat(interiorNamed("베이지")).isInstanceOf(Wall.class);

        Floor floor = (Floor) interiorNamed("체크");
        assertThat(floor.getPattern()).containsEntry("patternType", "check");
    }

    @Test
    @DisplayName("소품마다 색상 변형이 붙는다 — 단색인 소품은 옵션 하나짜리다")
    void create_prop_carriesItsColorVariant() {
        Prop deskChair = (Prop) interiorNamed("Desk & Chair");
        assertThat(deskChair.getVariant()).isNotNull();
        assertThat(deskChair.getVariant().getOptions()).hasSize(4);
        assertThat(deskChair.getVariant().getId())
                .isEqualTo(SeedId.of(SeedId.INTERIOR_VARIANT, "DESK_CHAIR_INTERIOR_VARIANT"));

        Prop addressBook = (Prop) interiorNamed("Address Book");
        assertThat(addressBook.getVariant()).isNotNull();
        assertThat(addressBook.getVariant().getOptions())
                .singleElement()
                .satisfies(option -> assertThat(option.getSwatchColor()).isEqualTo("#EF4546"));
    }

    @Test
    @DisplayName("소품이 uiProperties 를 생략하면 기본 조작 옵션이 들어간다")
    void create_prop_defaultUiProperties() {
        Prop prop = (Prop) interiorNamed("Rug");

        assertThat(prop.getUiProperties())
                .containsEntry("anchor", "center")
                .containsEntry("draggable", true)
                .containsEntry("scalable", false);
    }

    @Test
    @DisplayName("여러 번 만들어도 옵션과 변형이 누적되지 않는다 — 명세를 공유하는 컬렉션에 붙이지 않는다")
    void create_calledTwice_doesNotAccumulate() {
        factory.create(spec, assets);
        SeedEntityFactory.SeedEntities second = factory.create(spec, assets);

        Prop deskChair = (Prop) second.interiors().stream()
                .filter(interior -> "Desk & Chair".equals(interior.getName()))
                .findFirst()
                .orElseThrow();
        Handle handle = (Handle) second.decorations().stream()
                .filter(decoration -> "클래식 손잡이".equals(decoration.getName()))
                .findFirst()
                .orElseThrow();

        assertThat(deskChair.getVariant().getOptions()).hasSize(4);
        assertThat(handle.getVariants()).hasSize(3);
    }

    @Test
    @DisplayName("명세가 참조하는 이미지의 asset 이 없으면 어느 파일인지 알려주며 실패한다")
    void create_missingAsset_throws() {
        assertThatThrownBy(() -> factory.create(spec, Map.of()))
                .isInstanceOf(SeedException.class)
                .hasMessageContaining(".png");
    }

    private umonaz.omnibus.decoration.domain.model.DoorDecoration find(final String name) {
        return factory.create(spec, assets).decorations().stream()
                .filter(decoration -> name.equals(decoration.getName()))
                .findFirst()
                .orElseThrow();
    }

    private umonaz.omnibus.interior.rdb.entity.Interior interiorNamed(final String name) {
        return factory.create(spec, assets).interiors().stream()
                .filter(interior -> name.equals(interior.getName()))
                .findFirst()
                .orElseThrow();
    }
}
