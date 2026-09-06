package umonaz.omnibus.postit.entitlement;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 이 패키지의 @DataJpaTest 가 공유하는 부트 설정.
 *
 * <p>감사(auditing)를 켜 두는 것은 권한 행의 CREATED_AT 이 NOT NULL 이고, 차감 순서(산 순서)가
 * 그 값으로 정해지기 때문이다.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@EntityScan(basePackages = "umonaz.omnibus")
@EnableJpaRepositories(basePackages = "umonaz.omnibus")
@EnableJpaAuditing
public class OwnerOnlyEntitlementTestConfig {}
