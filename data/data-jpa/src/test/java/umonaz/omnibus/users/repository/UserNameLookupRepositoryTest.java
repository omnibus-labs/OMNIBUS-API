package umonaz.omnibus.users.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 푸시 문구에 실을 이름 한 칸을 읽는 조회.
 *
 * <p>발송 경로는 커밋 뒤 별도 스레드라 여기서 터져도 업무는 성공한 채로 남고, 잠금화면만 조용히 비는 것으로 끝난다. JPQL 문자열은
 * 애플리케이션이 뜰 때까지 검증되지 않으므로 실제 쿼리를 한 번 태운다.
 */
// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("UserRepository — 푸시 문구용 이름 조회")
class UserNameLookupRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("사용자의 이름만 읽는다")
    void 이름_조회() {
        Users user = entityManager.persist(user("지연"));

        assertThat(userRepository.findNameById(user.getId())).contains("지연");
    }

    @Test
    @DisplayName("이름을 채우지 않은 사용자는 비어 돌아온다 — 호출부가 기본 문구로 대체한다")
    void 이름_없음() {
        Users user = entityManager.persist(user(null));

        assertThat(userRepository.findNameById(user.getId())).isEmpty();
    }

    @Test
    @DisplayName("그 사이 탈퇴한 사용자는 비어 돌아온다")
    void 없는_사용자() {
        assertThat(userRepository.findNameById(UUID.randomUUID())).isEmpty();
    }

    private static Users user(final String name) {
        return Users.builder()
                .name(name)
                .gender(Gender.FEMALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .userCode(UUID.randomUUID().toString().substring(0, 8))
                .build();
    }
}
