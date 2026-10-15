package umonaz.omnibus.seed.resource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import umonaz.omnibus.constant.required.RequiredBucketName;
import umonaz.omnibus.seed.common.SeedException;
import umonaz.omnibus.seed.common.constant.progress.ProgressBarColorCode;
import umonaz.omnibus.seed.spec.ResourceSpec;
import umonaz.omnibus.seed.spec.ResourceSpecLoader;
import umonaz.omnibus.seed.util.SeedProgress;

/**
 * 시드가 심을 이미지를 클래스패스에서 모은다.
 *
 * <p>폴더에 있는 이미지는 전부 asset 대상이다. 명세에 적을 필요가 없고, 새 이미지를 넣으면 다음 실행에 그대로 딸려 들어간다.
 *
 * <p>검사는 폴더 존재 여부가 아니라 "명세가 참조하는 이미지가 전부 발견됐는지"로 한다. 폴더가 통째로 없어도, 폴더는 있는데 파일 하나가 빠져도 같은 방식으로 걸리고, 리소스가 없는 게
 * 정상인 버킷(SERVICE)은 자연히 통과한다.
 */
@Component
@Slf4j
public class ResourceScanner {

    private final String assetUrlPrefix;

    private final ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

    public ResourceScanner(@Value("${asset.full-url}") final String assetUrlPrefix) {
        this.assetUrlPrefix = assetUrlPrefix;
    }

    public List<SeedResource> scan(final ResourceSpec spec) {
        List<SeedResource> resources = new ArrayList<>();

        for (RequiredBucketName bucket : SeedProgress.track(
                "필요한 서버 자원 확인", ProgressBarColorCode.YELLOW, "폴더", List.of(RequiredBucketName.values()))) {
            resources.addAll(scanFolder(bucket));
        }

        verifyFileNamesUnique(resources);
        verifySpecImagesFound(spec, resources);

        return resources;
    }

    private List<SeedResource> scanFolder(final RequiredBucketName bucket) {
        String folder = bucket.getFolderName().getFolderName();

        try {
            return Arrays.stream(resolver.getResources("classpath*:" + folder + "/*"))
                    .filter(SeedResource::isImage)
                    .map(resource -> SeedResource.of(bucket, resource, assetUrlPrefix))
                    .toList();
        } catch (IOException e) {
            throw new SeedException("서버 자원[폴더: " + folder + "] 확인 중 오류가 발생했습니다.", e);
        }
    }

    /**
     * 폴더가 달라도 파일 이름이 겹치면 세운다.
     *
     * <p>asset 의 기본키는 폴더를 뺀 파일 이름에서만 유도한다. 그래서 같은 이름이 두 폴더에 있으면 두 이미지가 같은 asset 행을 가리키고, 명세가 어느 쪽을
     * 참조했든 나중에 올라간 이미지가 내려간다. 이름을 붙이는 규칙을 바꾸면 이미 심긴 asset 의 기본키가 전부 달라지므로, 규칙은 두고 겹치는 순간을 막는다.
     */
    static void verifyFileNamesUnique(final List<SeedResource> resources) {
        Set<String> seen = new HashSet<>();
        List<String> duplicates = resources.stream()
                .map(SeedResource::fileName)
                .filter(fileName -> !seen.add(fileName))
                .distinct()
                .sorted()
                .toList();

        if (!duplicates.isEmpty()) {
            throw new SeedException("여러 폴더에 같은 이름의 이미지가 있습니다: " + duplicates);
        }
    }

    private static void verifySpecImagesFound(final ResourceSpec spec, final List<SeedResource> resources) {
        Set<String> found = resources.stream().map(SeedResource::fileName).collect(Collectors.toSet());

        List<String> missing = ResourceSpecLoader.referencedImages(spec).stream()
                .filter(image -> !found.contains(image))
                .sorted()
                .toList();

        if (!missing.isEmpty()) {
            throw new SeedException("명세가 참조하는 이미지를 클래스패스에서 찾지 못했습니다: " + missing);
        }
    }
}
