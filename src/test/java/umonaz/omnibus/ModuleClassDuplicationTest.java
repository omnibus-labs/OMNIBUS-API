package umonaz.omnibus;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.jar.JarFile;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 모놀리스 클래스패스에 같은 이름의 클래스가 두 모듈에서 올라오지 않는지 확인한다.
 *
 * <p>같은 FQCN 이 두 jar 에 있으면 컴파일은 모듈마다 따로 되어 통과하지만, 실행 시에는 클래스패스 앞쪽 하나만
 * 로드되고 나머지는 조용히 가려진다. {@code core:api-core} 와 {@code core:auth-core} 가 각자
 * {@code umonaz.omnibus.config.WebConfig} 를 두어, 어느 설정이 살아남는지가 jar 순서에 달려 있었다.
 */
@DisplayName("모놀리스 클래스패스 — 모듈 간 클래스 중복")
class ModuleClassDuplicationTest {

    private static final Path PROJECT_ROOT = Path.of("").toAbsolutePath();

    @Test
    @DisplayName("같은 이름의 클래스를 두 모듈이 함께 정의하지 않는다")
    void noClassIsDefinedByTwoModules() throws IOException {
        Map<String, List<String>> owners = new TreeMap<>();
        for (String entry : System.getProperty("java.class.path").split(File.pathSeparator)) {
            Path location = Path.of(entry).toAbsolutePath();
            if (!location.startsWith(PROJECT_ROOT) || !Files.exists(location)) {
                continue;
            }
            for (String className : classNames(location)) {
                owners.computeIfAbsent(className, k -> new ArrayList<>())
                        .add(PROJECT_ROOT.relativize(location).toString());
            }
        }

        owners.values().removeIf(locations -> locations.size() == 1);
        assertThat(owners).isEmpty();
    }

    private static List<String> classNames(Path location) throws IOException {
        if (Files.isDirectory(location)) {
            try (Stream<Path> files = Files.walk(location)) {
                return files.map(file -> location.relativize(file).toString().replace(File.separatorChar, '/'))
                        .filter(ModuleClassDuplicationTest::isClass)
                        .toList();
            }
        }
        try (JarFile jar = new JarFile(location.toFile())) {
            return jar.stream()
                    .map(jarEntry -> jarEntry.getName())
                    .filter(ModuleClassDuplicationTest::isClass)
                    .toList();
        }
    }

    private static boolean isClass(String name) {
        return name.endsWith(".class")
                && !name.endsWith("package-info.class")
                && !name.endsWith("module-info.class")
                && !name.startsWith("META-INF/");
    }
}
