package umonaz.omnibus.seed.resource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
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
