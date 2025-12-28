package asset;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import umonaz.omnibus.asset.repository.AssetRepository;

@SpringBootConfiguration
@EnableAutoConfiguration
@EntityScan(basePackages = "umonaz.omnibus")
@EnableJpaAuditing
@EnableJpaRepositories(basePackageClasses = AssetRepository.class)
public class AssetRepositoryTestJpaConfig {

    @Autowired
    AssetRepository assetRepository;

}
