package umonaz.omnibus.door.repository;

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
import umonaz.omnibus.door.domain.model.Door;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("DoorRepository — 무료 지우개 잔량 차감")
class DoorEraserRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private DoorRepository doorRepository;

    @Autowired
    private TestEntityManager entityManager;

    private UUID persistDoorWithEraserCount(final int eraserCount) {
        Door door =
                entityManager.persist(Door.builder().eraserCount(eraserCount).build());
        entityManager.flush();
        entityManager.clear();
        return door.getId();
    }

    @Test
    @DisplayName("잔량이 남아 있으면 1 을 깎고 갱신한 행 수 1 을 돌려준다")
    void 잔량이_있으면_차감한다() {
        UUID doorId = persistDoorWithEraserCount(3);

        assertThat(doorRepository.decreaseEraserCount(doorId)).isEqualTo(1);
        assertThat(doorRepository.findEraserCountById(doorId)).contains(2);
    }

    @Test
    @DisplayName("잔량이 0 이면 아무 행도 갱신하지 않아 0 아래로 내려가지 않는다")
    void 잔량이_없으면_차감하지_않는다() {
        UUID doorId = persistDoorWithEraserCount(0);

        assertThat(doorRepository.decreaseEraserCount(doorId)).isZero();
        assertThat(doorRepository.findEraserCountById(doorId)).contains(0);
    }

    @Test
    @DisplayName("마지막 한 번을 쓰고 나면 다음 차감은 막힌다")
    void 마지막_차감_이후에는_막힌다() {
        UUID doorId = persistDoorWithEraserCount(1);

        assertThat(doorRepository.decreaseEraserCount(doorId)).isEqualTo(1);
        assertThat(doorRepository.decreaseEraserCount(doorId)).isZero();
        assertThat(doorRepository.findEraserCountById(doorId)).contains(0);
    }

    @Test
    @DisplayName("잔량을 지정하지 않고 문을 만들면 무료 지급 횟수를 갖는다")
    void 문_생성시_기본_지급량을_갖는다() {
        Door door = entityManager.persist(Door.builder().build());
        entityManager.flush();
        entityManager.clear();

        assertThat(doorRepository.findEraserCountById(door.getId())).contains(Door.FREE_ERASER_ALLOWANCE);
    }
}
