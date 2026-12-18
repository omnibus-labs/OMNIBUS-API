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
