package umonaz.omnibus.news.repository;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 이 패키지의 @DataJpaTest 가 공유하는 부트 설정.
 *
 * <p>테스트마다 중첩 @SpringBootConfiguration 을 두면 같은 패키지에서 후보가 둘이 되어
 * "Found multiple @SpringBootConfiguration annotated classes" 로 컨텍스트 로딩이 통째로 실패한다.
 * ({@code PostItRepositoryTestConfig} 와 같은 이유다.)
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@EntityScan(basePackages = "umonaz.omnibus")
@EnableJpaRepositories(basePackages = "umonaz.omnibus")
@EnableJpaAuditing
public class NewsRepositoryTestConfig {}
