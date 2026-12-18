package umonaz.omnibus.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Flyway 마이그레이션 목록")
class MigrationCatalogTest {

    private static final String MIGRATION_LOCATION = "db/migration";

    private static final Pattern MIGRATION_FILE_NAME =
            Pattern.compile("^V(?<version>[0-9]+(?:\\.[0-9]+)*)__(?<description>[A-Za-z0-9_]+)\\.sql$");

    @Test
    @DisplayName("같은 버전을 가진 마이그레이션이 둘 이상 있으면 안 된다 — 있으면 Flyway 가 기동에서 멈춘다")
    void 버전은_겹치지_않는다() {
        Map<List<Integer>, List<String>> byVersion =
                마이그레이션_파일들().stream().collect(Collectors.groupingBy(MigrationCatalogTest::버전_마디, Collectors.toList()));

        List<String> 겹친_것들 = byVersion.values().stream()
                .filter(files -> files.size() > 1)
                .map(files -> String.join(" | ", files.stream().sorted().toList()))
                .sorted()
                .toList();

        assertThat(겹친_것들).as("같은 버전을 쓰는 마이그레이션이 있습니다. 나중에 머지된 쪽의 버전을 올려 주세요").isEmpty();
    }

    @Test
    @DisplayName("마이그레이션 파일 이름은 V{버전}__{설명}.sql 형식을 지킨다")
    void 파일_이름_형식을_지킨다() {
        List<String> 형식이_어긋난_것들 = 마이그레이션_파일들().stream()
                .filter(name -> !MIGRATION_FILE_NAME.matcher(name).matches())
                .sorted()
                .toList();

        assertThat(형식이_어긋난_것들).as("Flyway 가 읽지 못하거나 다른 버전으로 해석할 수 있는 이름입니다").isEmpty();
    }

    private static List<String> 마이그레이션_파일들() {
        URL location = Objects.requireNonNull(
                MigrationCatalogTest.class.getClassLoader().getResource(MIGRATION_LOCATION),
                "클래스패스에서 " + MIGRATION_LOCATION + " 를 찾지 못했습니다");

        try (Stream<Path> files = Files.list(Path.of(location.toURI()))) {
            return files.filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".sql"))
                    .sorted()
                    .toList();
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException("마이그레이션 디렉터리를 읽지 못했습니다", e);
        }
    }

    private static List<Integer> 버전_마디(final String fileName) {
        Matcher matcher = MIGRATION_FILE_NAME.matcher(fileName);
        if (!matcher.matches()) {
            return List.of(fileName.hashCode());
        }

        List<Integer> parts = new ArrayList<>();
        for (String part : matcher.group("version").split("\\.")) {
            parts.add(Integer.parseInt(part));
        }
        return parts;
    }
}
