package umonaz.omnibus.seed.resource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import umonaz.omnibus.constant.required.RequiredBucketName;
import umonaz.omnibus.seed.common.SeedException;
import umonaz.omnibus.seed.spec.ResourceSpec;
import umonaz.omnibus.seed.spec.ResourceSpecLoader;

class ResourceScannerTest {

    private static final String URL_PREFIX = "http://localhost:8808/api/asset/";

    private final ResourceScanner scanner = new ResourceScanner(URL_PREFIX);

    private final ResourceSpec spec = new ResourceSpecLoader(new ClassPathResource("seed/resources.yml")).load();

    @Test
    @DisplayName("명세에 없는 이미지도 폴더에 있으면 전부 걷어 온다 — 새 이미지를 넣기만 해도 asset 이 된다")
    void scan_collectsEveryImageIncludingOnesNotInSpec() {
        List<SeedResource> resources = scanner.scan(spec);

        Set<String> fileNames = resources.stream().map(SeedResource::fileName).collect(Collectors.toSet());

        // 명세가 참조하는 이미지
        assertThat(fileNames).contains("door_purple.png", "handle_0.png");
        // 명세에 없지만 폴더에 있는 이미지
        assertThat(fileNames).contains("room_background.png", "room_background_blue.png", "lamp_0.png");
    }

    @Test
    @DisplayName("리소스가 없는 것이 정상인 버킷(SERVICE) 때문에 실패하지 않는다")
    void scan_bucketWithoutFolder_doesNotThrow() {
        assertThat(scanner.scan(spec)).isNotEmpty();
    }

    @Test
    @DisplayName("같은 파일은 항상 같은 asset_id 를 받는다 — 두 번 스캔해도 동일")
    void scan_twice_producesSameAssetIds() {
        var first = scanner.scan(spec).stream()
                .collect(Collectors.toMap(SeedResource::fileName, r -> r.asset().getId()));
        var second = scanner.scan(spec).stream()
                .collect(Collectors.toMap(SeedResource::fileName, r -> r.asset().getId()));

        assertThat(first).isEqualTo(second);
    }

    @Test
    @DisplayName("asset 의 파일명·해시·URI 가 모두 asset_id 에서 유도돼 실행마다 같다")
    void scan_derivesStableFileNameAndUri() {
        SeedResource resource = scanner.scan(spec).stream()
                .filter(r -> r.fileName().equals("door_purple.png"))
                .findFirst()
                .orElseThrow();

        assertThat(resource.asset().getFileName()).isEqualTo(resource.asset().getId() + "door_purple.png");
        assertThat(resource.asset().getFullURI())
                .isEqualTo(URL_PREFIX + resource.asset().getEncryptFileName());
    }

    @Test
    @DisplayName("실제 폴더에는 이름이 겹치는 이미지가 없다")
    void scan_realFolders_carryNoDuplicateFileName() {
        assertThat(scanner.scan(spec)).extracting(SeedResource::fileName).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("폴더가 달라도 파일 이름이 겹치면 어느 파일인지 알려주며 실패한다 — asset_id 가 이름에서만 유도된다")
    void verifyFileNamesUnique_sameNameInTwoFolders_throwsWithFileName() {
        List<SeedResource> collided = List.of(
                resourceNamed(RequiredBucketName.SIGN, "clock_0.png"),
                resourceNamed(RequiredBucketName.ROOM_ITEMS, "clock_0.png"));

        assertThatThrownBy(() -> ResourceScanner.verifyFileNamesUnique(collided))
                .isInstanceOf(SeedException.class)
                .hasMessageContaining("clock_0.png");
    }

    @Test
    @DisplayName("명세가 참조하는 이미지가 클래스패스에 없으면 어느 파일인지 알려주며 실패한다")
    void scan_specReferencesMissingImage_throwsWithFileName() {
        ResourceSpec broken = new ResourceSpec(
                List.of(new ResourceSpec.PaintSpec(
                        "없는_도어", "does_not_exist.png", "없는 도어", "purple", null, null, null, null)),
                null,
                null,
                null,
                null,
                null,
                null);

        assertThatThrownBy(() -> scanner.scan(broken))
                .isInstanceOf(SeedException.class)
                .hasMessageContaining("does_not_exist.png");
    }

    private static SeedResource resourceNamed(final RequiredBucketName bucket, final String fileName) {
        return SeedResource.of(
                bucket,
                new ByteArrayResource(new byte[0]) {

                    @Override
                    public String getFilename() {
                        return fileName;
                    }
                },
                URL_PREFIX);
    }
}
