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

/**
 * {@code db/migration} 목록 자체를 검사한다.
 *
 * <p>Flyway 는 같은 버전을 둘 발견하면 {@code Found more than one migration with version ...} 으로 <b>기동 자체를
 * 멈춘다.</b> 한 개도 적용하지 않고 멈추므로 증상은 「배포된 서버가 뜨지 않는다」로 나타난다.
 *
 * <p>이 검사가 없으면 그 사실을 배포 전에 알 방법이 없다. 마이그레이션 버전은 날짜라 <b>같은 날 두 브랜치가
 * 같은 번호를 집는 일이 자연스럽게 일어나는데</b>, 각자의 브랜치에서는 번호가 하나뿐이라 양쪽 모두 초록불이고
 * 충돌은 머지된 뒤에야 생긴다. 리뷰는 남의 브랜치가 무슨 번호를 집었는지 모른다.
 *
 * <p>그런데 이 저장소의 테스트는 DB 를 띄우지 않으려고 전부 {@code spring.flyway.enabled=false} 로 돌아
 * (25개 테스트) <b>마이그레이션 디렉터리를 여는 테스트가 하나도 없었다.</b> 파일을 읽기만 하는 검사를 여기 둔다.
 * DB 도 스프링 컨텍스트도 필요 없으므로 {@code ./gradlew test} 에 그대로 얹힌다.
 *
 * <p>버전을 <b>문자열이 아니라 숫자 마디로</b> 비교하는 것은 Flyway 가 그렇게 보기 때문이다. {@code 2026.9.14}
 * 와 {@code 2026.09.14} 는 글자로는 다르지만 Flyway 에게는 같은 버전이라, 문자열로만 견주면 정작 사람 눈에도
 * 안 띄는 쪽을 놓친다.
 */
@DisplayName("Flyway 마이그레이션 목록")
class MigrationCatalogTest {

    private static final String MIGRATION_LOCATION = "db/migration";

    /** Flyway 의 기본 규칙: {@code V} + 버전 + {@code __} + 설명 + {@code .sql}. */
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

    /**
     * 파일 이름에서 Flyway 가 보는 버전을 뽑는다.
     *
     * <p>마디마다 정수로 바꾸는 것이 요점이다. {@code 2026.09.14} 와 {@code 2026.9.14} 는 Flyway 에게 같은
     * 버전이므로 여기서도 같은 값이 나와야 겹침으로 잡힌다.
     *
     * <p>형식이 어긋난 이름은 파일 이름 자체를 열쇠로 쓴다. 그런 파일이 서로 겹칠 일은 없고, 형식은
     * {@link #파일_이름_형식을_지킨다()} 가 따로 잡는다.
     */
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
