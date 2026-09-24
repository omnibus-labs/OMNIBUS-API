package umonaz.omnibus.ad.ssv;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** 이 패키지의 @DataJpaTest 가 공유하는 부트 설정. */
@SpringBootConfiguration
@EnableAutoConfiguration
@EntityScan(basePackages = "umonaz.omnibus")
@EnableJpaRepositories(basePackages = "umonaz.omnibus")
@EnableJpaAuditing
public class RewardedAdSsvTestConfig {}
