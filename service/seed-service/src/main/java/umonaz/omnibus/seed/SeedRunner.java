package umonaz.omnibus.seed;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import umonaz.omnibus.seed.resource.ResourceScanner;
import umonaz.omnibus.seed.resource.SeedResource;
import umonaz.omnibus.seed.spec.ResourceSpec;
import umonaz.omnibus.seed.spec.ResourceSpecLoader;
import umonaz.omnibus.seed.step.BucketProvisioner;
import umonaz.omnibus.seed.step.DatabaseProvisioner;
import umonaz.omnibus.seed.step.LegacyResourceSweeper;
import umonaz.omnibus.seed.step.ResourceUploader;

/**
 * 시드 실행 순서.
 *
 * <p>단계마다 입력과 출력이 분명하다. 나중에 배치로 옮긴다면 각 단계가 그대로 하나의 Step 이 된다.
 *
 * <p>몇 번을 돌려도 결과가 같다. 기본키를 명세의 key 와 파일 이름에서 유도하고 모든 INSERT 가 IGNORE 라, 이미 들어간 것은 건너뛰고 새로 추가된 것만 반영된다.
 */
@Component
@RequiredArgsConstructor
public class SeedRunner implements ApplicationRunner {

    private final ResourceSpecLoader resourceSpecLoader;

    private final BucketProvisioner bucketProvisioner;

    private final ResourceScanner resourceScanner;

    private final ResourceUploader resourceUploader;

    private final DatabaseProvisioner databaseProvisioner;

    private final LegacyResourceSweeper legacyResourceSweeper;

    private final SeedReport seedReport;

    @Override
    public void run(final ApplicationArguments args) {
        Instant startedAt = Instant.now();

        // 1. 무엇을 심을지 읽는다.
        ResourceSpec spec = resourceSpecLoader.load();

        // 2. 운영에 필요한 버킷을 확인하고 없으면 만든다.
        bucketProvisioner.execute();

        // 3. 클래스패스에서 이미지를 모으고, 명세가 참조하는 이미지가 전부 있는지 확인한다.
        List<SeedResource> resources = resourceScanner.scan(spec);

        // 4. 버킷에 올린다.
        resourceUploader.execute(resources);

        // 5. 데이터베이스에 반영한다.
        Map<String, Integer> inserted = databaseProvisioner.execute(spec, resources);

        // 6. 회수 표시된 옛 자원을 버킷에서 지운다. 마이그레이션은 버킷에 손을 댈 수 없어 여기서 맡는다.
        int sweptObjects = legacyResourceSweeper.execute();

        // 7. 무엇이 들어갔는지 한 화면에 정리한다.
        seedReport.print(
                resources.size(),
                ResourceSpecLoader.referencedImages(spec).size(),
                sweptObjects,
                inserted,
                Duration.between(startedAt, Instant.now()));
    }
}
