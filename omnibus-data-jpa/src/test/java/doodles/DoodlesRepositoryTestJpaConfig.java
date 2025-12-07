package doodles;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import umonaz.omnibus.doodles.repository.DoodlesRepository;

@SpringBootConfiguration
@EnableAutoConfiguration
@EnableJpaRepositories(basePackageClasses = DoodlesRepository.class)
@EntityScan(basePackages = "umonaz.omnibus")
public class DoodlesRepositoryTestJpaConfig {

}
