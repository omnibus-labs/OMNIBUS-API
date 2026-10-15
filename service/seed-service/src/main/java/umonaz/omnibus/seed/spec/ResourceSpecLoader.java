package umonaz.omnibus.seed.spec;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import umonaz.omnibus.seed.common.SeedException;

/**
 * 리소스 명세 파일을 읽어 검증한다.
 *
 * <p>모르는 필드가 있으면 실패한다. 오타 난 키를 조용히 무시한 채 값이 비어 있는 상태로 시드가 도는 것보다, 로딩에서 뜨는 편이 낫다.
 */
@Component
public class ResourceSpecLoader {

    private final Resource specFile;

    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory())
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .findAndRegisterModules();

    public ResourceSpecLoader(@Value("classpath:seed/resources.yml") final Resource specFile) {
        this.specFile = specFile;
    }

    public ResourceSpec load() {
        try (InputStream in = specFile.getInputStream()) {
            ResourceSpec spec = yamlMapper.readValue(in, ResourceSpec.class);
            verifyKeysUnique(spec);
            verifyDefaultOptionComesFirst(spec);
            verifyPropImageIsTheFirstPaletteColor(spec);
            return spec;
        } catch (IOException e) {
            throw new SeedException("리소스 명세를 읽지 못했습니다: " + specFile.getFilename(), e);
        }
    }

    /** 명세가 참조하는 이미지 이름 전부. 폴더 스캔 결과에 다 있는지 확인하는 데 쓴다. */
    public static Set<String> referencedImages(final ResourceSpec spec) {
        return Stream.of(
                        nullSafe(spec.paints()).stream().map(ResourceSpec.PaintSpec::image),
                        nullSafe(spec.handles()).stream().map(ResourceSpec.HandleSpec::image),
                        nullSafe(spec.handles()).stream()
                                .flatMap(handle -> nullSafe(handle.variants()).stream())
                                .map(ResourceSpec.HandleVariantSpec::image),
                        nullSafe(spec.signs()).stream().map(ResourceSpec.SignSpec::image),
                        nullSafe(spec.walls()).stream().map(ResourceSpec.WallSpec::image),
                        nullSafe(spec.floors()).stream().map(ResourceSpec.FloorSpec::image),
                        nullSafe(spec.props()).stream().map(ResourceSpec.PropSpec::image),
                        nullSafe(spec.props()).stream()
                                .map(ResourceSpec.PropSpec::variant)
                                .filter(Objects::nonNull)
                                .flatMap(variant -> nullSafe(variant.options()).stream())
                                .map(ResourceSpec.OptionSpec::image),
                        nullSafe(spec.flyers()).stream().map(ResourceSpec.FlyerSpec::image))
                .flatMap(Function.identity())
                .collect(Collectors.toSet());
    }

    /** key 가 겹치면 기본키가 겹쳐 뒤엣것이 조용히 사라진다. */
    private static void verifyKeysUnique(final ResourceSpec spec) {
        List<String> keys = Stream.of(
                        keysOf(spec.paints(), ResourceSpec.PaintSpec::key),
                        keysOf(spec.handles(), ResourceSpec.HandleSpec::key),
                        keysOf(spec.signs(), ResourceSpec.SignSpec::key),
                        keysOf(spec.walls(), ResourceSpec.WallSpec::key),
                        keysOf(spec.floors(), ResourceSpec.FloorSpec::key),
                        keysOf(spec.props(), ResourceSpec.PropSpec::key),
                        keysOf(spec.flyers(), ResourceSpec.FlyerSpec::key))
                .flatMap(List::stream)
                .toList();

        Set<String> seen = new HashSet<>();
        List<String> duplicates =
                keys.stream().filter(key -> !seen.add(key)).distinct().toList();

        if (!duplicates.isEmpty()) {
            throw new SeedException("리소스 명세에 key 가 중복됐습니다: " + duplicates);
        }
    }

    /**
     * 소품 색상 팔레트의 첫 자리는 기본 옵션이어야 한다.
     *
     * <p>앱은 소품 탭 썸네일과 방에 놓이는 그림을 팔레트 첫 색(colorIndex 0)으로 그린다. 첫 자리가 기본 옵션이 아니면, 서버가 방에 처음 심어 주는
     * {@code selectedColorName}(= 기본 옵션 이름)과 앱이 그리는 색이 서로 다른 색을 가리킨다.
     */
    private static void verifyDefaultOptionComesFirst(final ResourceSpec spec) {
        List<String> misplaced = nullSafe(spec.props()).stream()
                .filter(prop -> Objects.nonNull(prop.variant()))
                .filter(prop -> !defaultComesFirst(prop.variant()))
                .map(ResourceSpec.PropSpec::key)
                .toList();

        if (!misplaced.isEmpty()) {
            throw new SeedException("소품의 기본 옵션이 색상 팔레트 첫 자리가 아닙니다: " + misplaced);
        }
    }

    /**
     * 소품의 대표 이미지는 팔레트 첫 색의 그림이어야 한다.
     *
     * <p>탭 썸네일과 방 응답({@code CurrentPropResponse.imageUrl})이 쓰는 그림은 소품의 image 하나뿐인데, 앱이 고르는 색은 팔레트
     * 첫 자리다. 둘이 어긋나면 탭에 뜨는 색과 방에 놓이는 색이 달라진다.
     *
     * <p>이름만 보던 {@link #verifyDefaultOptionComesFirst} 로는 이 어긋남을 잡지 못한다. 기본 옵션이 첫 자리에 있어도 소품의 image 가
     * 다른 색의 그림이면 증상은 그대로다. 실제로 책상·책선반·시계 세 종이 이 상태였다.
     */
    private static void verifyPropImageIsTheFirstPaletteColor(final ResourceSpec spec) {
        List<String> mismatched = nullSafe(spec.props()).stream()
                .filter(prop -> Objects.nonNull(prop.variant()))
                .filter(prop -> !nullSafe(prop.variant().options()).isEmpty())
                .filter(prop -> !Objects.equals(
                        prop.image(), prop.variant().options().getFirst().image()))
                .map(ResourceSpec.PropSpec::key)
                .toList();

        if (!mismatched.isEmpty()) {
            throw new SeedException("소품의 대표 이미지가 색상 팔레트 첫 색의 그림과 다릅니다: " + mismatched);
        }
    }

    private static boolean defaultComesFirst(final ResourceSpec.VariantSpec variant) {
        List<ResourceSpec.OptionSpec> options = nullSafe(variant.options());

        return !options.isEmpty()
                && Objects.equals(variant.defaultOption(), options.getFirst().name());
    }

    private static <T> List<String> keysOf(final List<T> items, final Function<T, String> key) {
        return nullSafe(items).stream().map(key).toList();
    }

    private static <T> List<T> nullSafe(final List<T> items) {
        return Objects.isNull(items) ? List.of() : items;
    }
}
