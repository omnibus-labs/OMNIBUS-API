package umonaz.omnibus.users.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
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
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.UserLockPassword;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.users.exception.LockPasswordAlreadyRegisteredException;
import umonaz.omnibus.users.exception.LockPasswordNotRegisteredException;
import umonaz.omnibus.users.repository.UserLockPasswordRepository;

@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("LockPasswordJpaLoader·Saver — 잠금 비밀번호 저장·조회")
class LockPasswordJpaAdapterTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserLockPasswordRepository userLockPasswordRepository;

    private LockPasswordJpaLoader loader;
    private LockPasswordJpaSaver saver;
    private Users user;

    @BeforeEach
    void setUp() {
        loader = new LockPasswordJpaLoader(userLockPasswordRepository);
        saver = new LockPasswordJpaSaver(userLockPasswordRepository);
        user = entityManager.persist(Users.builder()
                .name("사용자")
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .door(entityManager.persist(Door.builder().build()))
                .build());
    }

    @Test
    @DisplayName("설정하면 사용자 기준으로 찾을 수 있다")
    void 설정하면_찾는다() {
        saver.register(UserLockPassword.register(user, "1234"));
        entityManager.clear();

        assertThat(loader.existsByUserId(user.getId())).isTrue();
        assertThat(loader.loadForUpdateByUserId(user.getId()).getUser().getId()).isEqualTo(user.getId());
    }

    @Test
    @DisplayName("같은 사용자의 두 번째 설정은 유니크 키에 걸려 이미 설정함으로 바뀐다")
    void 두_번째_설정은_거부한다() {
        saver.register(UserLockPassword.register(user, "1234"));

        assertThatThrownBy(() -> saver.register(UserLockPassword.register(user, "5678")))
                .isInstanceOf(LockPasswordAlreadyRegisteredException.class);
    }

    @Test
    @DisplayName("설정하지 않은 사용자는 미설정으로 거부한다")
    void 미설정은_거부한다() {
        assertThat(loader.existsByUserId(user.getId())).isFalse();
        assertThatThrownBy(() -> loader.loadForUpdateByUserId(user.getId()))
                .isInstanceOf(LockPasswordNotRegisteredException.class);
    }
}
