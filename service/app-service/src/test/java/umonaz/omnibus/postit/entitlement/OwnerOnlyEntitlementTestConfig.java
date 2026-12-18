package umonaz.omnibus.postit.entitlement;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootConfiguration
@EnableAutoConfiguration
@EntityScan(basePackages = "umonaz.omnibus")
@EnableJpaRepositories(basePackages = "umonaz.omnibus")
@EnableJpaAuditing
public class OwnerOnlyEntitlementTestConfig {}
