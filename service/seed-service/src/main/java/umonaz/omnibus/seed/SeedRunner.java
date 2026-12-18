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

        ResourceSpec spec = resourceSpecLoader.load();

        bucketProvisioner.execute();

        List<SeedResource> resources = resourceScanner.scan(spec);

        resourceUploader.execute(resources);

        Map<String, Integer> inserted = databaseProvisioner.execute(spec, resources);

        int sweptObjects = legacyResourceSweeper.execute();

        seedReport.print(
                resources.size(),
                ResourceSpecLoader.referencedImages(spec).size(),
                sweptObjects,
                inserted,
                Duration.between(startedAt, Instant.now()));
    }
}
