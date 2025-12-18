package doodles;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import umonaz.omnibus.doodles.repository.DoodleRepository;

@SpringBootConfiguration
@EnableAutoConfiguration
@EnableJpaRepositories(basePackageClasses = DoodleRepository.class)
@EntityScan(basePackages = "umonaz.omnibus")
@EnableJpaAuditing
public class DoodlesRepositoryTestJpaConfig {

}
