package umonaz.omnibus.seed.spec;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import umonaz.omnibus.seed.common.SeedException;

class ResourceSpecLoaderTest {

    private final ResourceSpecLoader loader = new ResourceSpecLoader(new ClassPathResource("seed/resources.yml"));

    @Test
    @DisplayName("실제 명세 파일이 빠짐없이 로딩된다")
    void load_realSpec_bindsEveryKind() {
        ResourceSpec spec = loader.load();

        assertThat(spec.paints()).hasSize(3);
        assertThat(spec.handles()).hasSize(4);
        assertThat(spec.signs()).hasSize(3);
        assertThat(spec.walls()).hasSize(3);
        assertThat(spec.floors()).hasSize(3);
        assertThat(spec.props()).hasSize(7);
    }

    @Test
    @DisplayName("손잡이마다 변형 3개가 붙는다")
    void load_realSpec_handlesHaveVariants() {
        ResourceSpec spec = loader.load();

        assertThat(spec.handles())
                .allSatisfy(handle -> assertThat(handle.variants()).hasSize(3));
    }

    @Test
    @DisplayName("소품마다 색상 변형이 붙는다 — 단색인 소품도 옵션 하나짜리 변형을 가진다")
    void load_realSpec_everyPropCarriesAColorVariant() {
        ResourceSpec spec = loader.load();

        assertThat(spec.props()).allSatisfy(prop -> {
            assertThat(prop.variant()).isNotNull();
            assertThat(prop.variant().options()).isNotEmpty().allSatisfy(option -> assertThat(option.swatchColor())
                    .startsWith("#"));
        });
    }

    @Test
    @DisplayName("isPaid / price 를 생략하면 무료로 본다")
    void priced_omitted_isFree() {
        ResourceSpec spec = loader.load();
        ResourceSpec.PaintSpec paint = spec.paints().getFirst();

        assertThat(paint.paid()).isFalse();
        assertThat(paint.priceOrZero()).isZero();
    }

    @Test
    @DisplayName("명세가 참조하는 이미지를 전부 모은다 — 손잡이 변형과 소품 옵션 이미지까지")
    void referencedImages_includesNestedImages() {
        Set<String> images = ResourceSpecLoader.referencedImages(loader.load());

        assertThat(images)
                .contains("door_purple.png", "handle_0.png", "handle_0_green.png", "clock_mint.png", "rug_brown.png");
    }

    @Test
    @DisplayName("모르는 필드가 있으면 로딩에서 실패한다 — 오타를 조용히 넘기지 않는다")
    void load_unknownField_throws() {
        ResourceSpecLoader broken = new ResourceSpecLoader(
                yaml(
                        """
                paints:
                    - key: TEST
                      image: a.png
                      name: 테스트
                      widht: 1.0
                """));

        assertThatThrownBy(broken::load).isInstanceOf(SeedException.class);
    }

    @Test
    @DisplayName("key 가 겹치면 실패한다 — 기본키가 겹쳐 한쪽이 조용히 사라지는 것을 막는다")
    void load_duplicateKey_throws() {
        ResourceSpecLoader broken = new ResourceSpecLoader(
                yaml(
                        """
                signs:
                    - key: SAME
                      image: sign_0.png
                      name: A
                    - key: SAME
                      image: sign_1.png
                      name: B
                """));

        assertThatThrownBy(broken::load).isInstanceOf(SeedException.class).hasMessageContaining("SAME");
    }

    @Test
    @DisplayName("기본 옵션이 팔레트 첫 자리가 아니면 실패한다 — 탭 썸네일과 방에 놓이는 색이 어긋나는 것을 막는다")
    void load_defaultOptionNotFirst_throws() {
        ResourceSpecLoader broken = new ResourceSpecLoader(
                yaml(
                        """
                props:
                    - key: WALL_CLOCK
                      image: clock_0.png
                      name: Wall Clock
                      width: 0.0801
                      aspectRatio: 0.8
                      position: { dx: 0.86, dy: 0.18 }
                      layerOrder: 2
                      variant:
                          key: CLOCK_INTERIOR_VARIANT
                          type: color
                          defaultOption: DEFAULT
                          options:
                              - { name: MINT, image: clock_mint.png, swatchColor: "#CEE5D0" }
                              - { name: DEFAULT, image: clock_0.png, swatchColor: "#363636" }
                """));

        assertThatThrownBy(broken::load).isInstanceOf(SeedException.class).hasMessageContaining("WALL_CLOCK");
    }

    @Test
    @DisplayName("소품의 대표 이미지가 팔레트 첫 색의 그림과 다르면 실패한다 — 이름만 맞아도 색은 어긋날 수 있다")
    void load_propImageNotTheFirstPaletteColor_throws() {
        ResourceSpecLoader broken = new ResourceSpecLoader(
                yaml(
                        """
                props:
                    - key: WALL_CLOCK
                      image: clock_0.png
                      name: Wall Clock
                      width: 0.0801
                      aspectRatio: 0.8
                      position: { dx: 0.86, dy: 0.18 }
                      layerOrder: 2
                      variant:
                          key: CLOCK_INTERIOR_VARIANT
                          type: color
                          defaultOption: MINT
                          options:
                              - { name: MINT, image: clock_mint.png, swatchColor: "#CEE5D0" }
                              - { name: DEFAULT, image: clock_0.png, swatchColor: "#363636" }
                """));

        assertThatThrownBy(broken::load)
                .isInstanceOf(SeedException.class)
                .hasMessageContaining("대표 이미지")
                .hasMessageContaining("WALL_CLOCK");
    }

    @Test
    @DisplayName("실제 명세의 모든 소품이 기본 옵션을 팔레트 첫 자리에 둔다")
    void load_realSpec_everyPropPutsItsDefaultOptionFirst() {
        assertThat(loader.load().props()).allSatisfy(prop -> assertThat(
                        prop.variant().options().getFirst().name())
                .isEqualTo(prop.variant().defaultOption()));
    }

    @Test
    @DisplayName("실제 명세의 모든 소품이 팔레트 첫 색의 그림을 대표 이미지로 쓴다")
    void load_realSpec_everyPropImageIsItsFirstPaletteColor() {
        assertThat(loader.load().props()).allSatisfy(prop -> assertThat(prop.image())
                .isEqualTo(prop.variant().options().getFirst().image()));
    }

    private static ByteArrayResource yaml(final String content) {
        return new ByteArrayResource(content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
