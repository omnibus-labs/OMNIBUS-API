package umonaz.omnibus.seed.step;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.seed.common.constant.progress.ProgressBarColorCode;
import umonaz.omnibus.seed.repository.impl.AdSeedRepository;
import umonaz.omnibus.seed.repository.impl.AssetProvisioningRepository;
import umonaz.omnibus.seed.repository.impl.DoorDecorationSeedRepository;
import umonaz.omnibus.seed.repository.impl.InteriorSeedRepository;
import umonaz.omnibus.seed.resource.SeedResource;
import umonaz.omnibus.seed.spec.ResourceSpec;
import umonaz.omnibus.seed.spec.SeedEntityFactory;
import umonaz.omnibus.seed.util.SeedProgress;

@Component
@RequiredArgsConstructor
public class DatabaseProvisioner {

    private final AssetProvisioningRepository assetProvisioningRepository;

    private final InteriorSeedRepository interiorSeedRepository;

    private final DoorDecorationSeedRepository doorDecorationSeedRepository;

    private final AdSeedRepository adSeedRepository;

    private final SeedEntityFactory seedEntityFactory;

    @Transactional
    public Map<String, Integer> execute(final ResourceSpec spec, final List<SeedResource> resources) {
        Map<String, Integer> inserted = new LinkedHashMap<>();

        SeedProgress.run(
                "DB 반영 · 자원",
                ProgressBarColorCode.MAGENTA,
                "건",
                resources.size(),
                () -> inserted.put("asset", assetProvisioningRepository.saveAll(resources)));

        SeedEntityFactory.SeedEntities entities = seedEntityFactory.create(spec, assetsByFileName(resources));

        SeedProgress.run(
                "DB 반영 · 인테리어",
                ProgressBarColorCode.CYAN,
                "건",
                entities.interiors().size(),
                () -> interiorSeedRepository
                        .saveAll(entities.interiors())
                        .forEach((query, count) -> inserted.merge(query.getTable(), count, Integer::sum)));

        SeedProgress.run(
                "DB 반영 · 문 장식",
                ProgressBarColorCode.CYAN,
                "건",
                entities.decorations().size(),
                () -> doorDecorationSeedRepository
                        .saveAll(entities.decorations())
                        .forEach((query, count) -> inserted.merge(query.getTable(), count, Integer::sum)));

        SeedProgress.run(
                "DB 반영 · 전단지",
                ProgressBarColorCode.CYAN,
                "건",
                entities.adImages().size(),
                () -> adSeedRepository
                        .saveAll(entities.adImages())
                        .forEach((query, count) -> inserted.merge(query.getTable(), count, Integer::sum)));

        return inserted;
    }

    private static Map<String, Asset> assetsByFileName(final List<SeedResource> resources) {
        return resources.stream().collect(Collectors.toMap(SeedResource::fileName, SeedResource::asset));
    }
}
