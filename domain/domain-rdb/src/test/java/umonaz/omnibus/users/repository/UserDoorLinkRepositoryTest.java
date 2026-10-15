package umonaz.omnibus.users.repository;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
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
import umonaz.omnibus.room.rdb.entity.Room;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("UserRepository — 문 연결(users.door_id)이 다른 저장에 덮이지 않는다")
class UserDoorLinkRepositoryTest {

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

    @Autowired
    private EntityManager em;

    private UUID userId;

    /** NICE 인증만 마친 가입 직후 사용자. 문도 방도 없다. */
    @BeforeEach
    void setUp() {
        userId = entityManager
                .persist(Users.builder()
                        .name("가입자")
                        .userCode("CODE-" + UUID.randomUUID().toString().substring(0, 8))
                        .phoneNumber("01000000001")
                        .gender(Gender.MALE)
                        .verificationAgency(VerificationAgency.NICE)
                        .ciHash("ci-" + UUID.randomUUID())
                        .diHash("di-" + UUID.randomUUID())
                        .build())
                .getId();
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("방을 만들어 저장해도, 읽은 뒤에 다른 요청이 연결한 문을 NULL 로 되돌리지 않는다")
    void 방_저장이_그사이_생긴_문을_지우지_않는다() {
        // 방 조회(방 lazy 생성)가 사용자를 읽은 시점 — 문이 아직 없다.
        Users stale = userRepository.findById(userId).orElseThrow();

        // 그 사이 GET /api/mydoor 가 문을 만들어 커밋한다. 벌크 UPDATE 라 위에서 읽어 둔 사용자에는 반영되지 않는다.
        Door door = entityManager.persist(Door.builder().build());
        entityManager.flush();
        em.createQuery("update Users u set u.door = :door where u.id = :id")
                .setParameter("door", door)
                .setParameter("id", userId)
                .executeUpdate();

        // 방 조회가 방을 만들어 저장한다. 전 칼럼 UPDATE 면 읽어 둔 door_id(NULL)가 그대로 다시 쓰여 문이 고아가 된다.
        userRepository.saveAndFlush(stale.setRelationShip(Room.empty()));
        entityManager.clear();

        Users reloaded = userRepository.findById(userId).orElseThrow();
        assertThat(reloaded.getDoor()).isNotNull();
        assertThat(reloaded.getDoor().getId()).isEqualTo(door.getId());
        assertThat(reloaded.getRoom()).isNotNull();
    }

    @Test
    @DisplayName("잠그고 읽는 조회는 다른 저장이 반영한 최신 문 연결을 본다")
    void 잠그고_읽으면_최신_문_연결을_본다() {
        Door door = entityManager.persist(Door.builder().build());
        entityManager.flush();
        em.createQuery("update Users u set u.door = :door where u.id = :id")
                .setParameter("door", door)
                .setParameter("id", userId)
                .executeUpdate();
        entityManager.clear();

        Users locked = userRepository.findForUpdateById(userId).orElseThrow();

        assertThat(locked.getDoor()).isNotNull();
        assertThat(locked.getDoor().getId()).isEqualTo(door.getId());
    }
}
