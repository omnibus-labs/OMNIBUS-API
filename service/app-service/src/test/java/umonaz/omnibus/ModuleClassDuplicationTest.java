package umonaz.omnibus;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.jar.JarFile;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("모놀리스 클래스패스 — 모듈 간 클래스 중복")
class ModuleClassDuplicationTest {

    private static final Path PROJECT_ROOT = findProjectRoot();

    @Test
    @DisplayName("같은 이름의 클래스를 두 모듈이 함께 정의하지 않는다")
    void noClassIsDefinedByTwoModules() throws IOException {
        Map<String, List<String>> owners = new TreeMap<>();
        Set<Path> scanned = new HashSet<>();
        for (String entry : System.getProperty("java.class.path").split(File.pathSeparator)) {
            Path location = Path.of(entry).toAbsolutePath();
            if (!location.startsWith(PROJECT_ROOT) || !Files.exists(location)) {
                continue;
            }
            scanned.add(location);
            for (String className : classNames(location)) {
                owners.computeIfAbsent(className, k -> new ArrayList<>())
                        .add(PROJECT_ROOT.relativize(location).toString());
            }
        }

        assertThat(scanned).as("훑은 모듈 위치").hasSizeGreaterThan(10);
        owners.values().removeIf(locations -> locations.size() == 1);
        assertThat(owners).isEmpty();
    }

    private static Path findProjectRoot() {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent()) {
            if (Files.exists(dir.resolve("settings.gradle"))) {
                return dir;
            }
        }
        throw new IllegalStateException("settings.gradle 을 찾지 못했습니다");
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
