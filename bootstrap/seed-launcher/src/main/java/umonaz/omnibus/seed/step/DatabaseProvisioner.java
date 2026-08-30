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

/**
 * 데이터베이스에 자원을 반영한다.
 *
 * <p>asset, 인테리어, 문 장식이 한 트랜잭션 안에서 처리된다. 예전처럼 단계를 나눠 두면 중간에 실패했을 때 asset 만 남고 그것을 참조해야 할 행은 없는 상태가 된다.
 *
 * <p>모든 INSERT 가 IGNORE 라서 이미 들어간 행은 건너뛴다. 반환값은 테이블별로 실제 새로 들어간 행 수다.
 */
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

        // asset 이 먼저다. 도메인 행이 asset_id 를 외래키로 참조한다.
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
