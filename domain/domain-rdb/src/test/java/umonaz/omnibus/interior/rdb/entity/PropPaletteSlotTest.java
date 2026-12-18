package umonaz.omnibus.interior.rdb.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.interior.rdb.entity.variant.InteriorVariant;
import umonaz.omnibus.interior.rdb.entity.variant.Option;

@DisplayName("Prop — 색상 옵션의 팔레트 자리")
class PropPaletteSlotTest {

    private Prop propWithPalette(final int colorCount) {
        Prop prop = Prop.builder().id(UUID.randomUUID()).name("Desk & Chair").build();

        InteriorVariant variant = InteriorVariant.builder()
                .id(UUID.randomUUID())
                .type("color")
                .defaultOptionName("DEFAULT")
                .build();
        prop.assignInteriorVariant(variant);

        for (int slot = 0; slot < colorCount; slot++) {
            Option option =
                    Option.builder().name("COLOR_" + slot).sortOrder(slot).build();
            option.setOptionId(variant, asset());
            variant.getOptions().add(option);
        }

        return prop;
    }

    private Asset asset() {
        return Asset.builder()
                .id(UUID.randomUUID())
                .fullURI("https://cdn.example.com/" + UUID.randomUUID() + ".png")
                .build();
    }

    private Option 색을_등록한다(final Prop prop, final String name) {
        Option option = Option.builder().name(name).build();
        prop.setRelationShip(asset(), option);
        return option;
    }

    @Test
    @DisplayName("새로 등록한 색은 팔레트 맨 뒤에 붙는다 — 기본색의 첫 자리를 빼앗지 않는다")
    void 맨_뒤에_붙는다() {
        Prop prop = propWithPalette(4);

        assertThat(색을_등록한다(prop, "MINT").getSortOrder()).isEqualTo(4);
    }

    @Test
    @DisplayName("색이 하나도 없던 소품의 첫 색은 0 번을 받는다")
    void 첫_색은_영번이다() {
        Prop prop = Prop.builder().id(UUID.randomUUID()).name("Lamp").build();

        assertThat(색을_등록한다(prop, "DEFAULT").getSortOrder()).isZero();
    }

    @Test
    @DisplayName("중간 색을 지운 팔레트에서도 자리가 겹치지 않는다")
    void 자리가_겹치지_않는다() {
        Prop prop = propWithPalette(3);
        prop.getVariant().getOptions().removeIf(option -> "COLOR_1".equals(option.getName()));

        assertThat(색을_등록한다(prop, "MINT").getSortOrder()).isEqualTo(3);
    }

    @Test
    @DisplayName("자리를 지정해 온 옵션은 그대로 둔다 — 시드는 명세 순서를 실어 보낸다")
    void 지정된_자리는_지킨다() {
        Prop prop = propWithPalette(2);

        Option option = Option.builder().name("DEFAULT").sortOrder(0).build();
        prop.setRelationShip(asset(), option);

        assertThat(option.getSortOrder()).isZero();
    }

    @Test
    @DisplayName("등록한 색이 팔레트에 실제로 담긴다")
    void 팔레트에_담긴다() {
        Prop prop = propWithPalette(2);

        색을_등록한다(prop, "MINT");

        assertThat(prop.getVariant().getOptions())
                .extracting(Option::getName)
                .containsExactly("COLOR_0", "COLOR_1", "MINT");
    }
}
