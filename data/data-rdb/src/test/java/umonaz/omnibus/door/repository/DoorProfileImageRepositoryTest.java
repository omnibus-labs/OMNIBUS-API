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
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("DoorRepository — 문 주인의 프로필 이미지")
class DoorProfileImageRepositoryTest {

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

    private int sequence = 0;

    private Users persistUserWithDoor(final Asset image) {
        Users user = entityManager.persist(Users.builder()
                .name("문주인")
                .userCode("CODE-" + UUID.randomUUID().toString().substring(0, 8))
                .phoneNumber("010%08d".formatted(sequence++))
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .image(image)
                .build()
                .setRelationShip(Door.builder().build()));
        entityManager.flush();
        entityManager.clear();
        return user;
    }

    private Asset profileImage() {
        return Asset.builder()
                .fullURI("https://cdn.example.com/api/asset/abc123")
                .contentType("image/png")
                .assetType(AssetType.SERVICE)
                .build();
    }

    /** 조회 결과를 세션에서 떼어 낸다. 트랜잭션이 끝난 뒤 컨트롤러가 응답 DTO 를 만드는 시점과 같은 상태다. */
    private Door detached(final Door door) {
        entityManager.clear();
        return door;
    }

    @Test
    @DisplayName("사용자 기준 조회 — 세션이 닫힌 뒤에도 주인의 프로필 이미지를 읽을 수 있다")
    void findByUserId_initializesOwnerProfileImage() {
        // 프로필 이미지를 함께 읽지 않으면 여기서 LazyInitializationException 이 난다.
        // 피드가 GET /api/door/by-user/{id} 로 문 주인을 읽어 오다 500 으로 떨어지던 경로다.
        Users user = persistUserWithDoor(profileImage());

        Door door = detached(doorRepository.findByUserId(user.getId()).orElseThrow());

        assertThat(door.getUser().getImage().getFullURI()).isEqualTo("https://cdn.example.com/api/asset/abc123");
    }

    @Test
    @DisplayName("문 ID 기준 조회 — 세션이 닫힌 뒤에도 주인의 프로필 이미지를 읽을 수 있다")
    void findWithDetailsById_initializesOwnerProfileImage() {
        Users user = persistUserWithDoor(profileImage());
        UUID doorId = user.getDoor().getId();

        Door door = detached(doorRepository.findWithDetailsById(doorId).orElseThrow());

        assertThat(door.getUser().getImage().getFullURI()).isEqualTo("https://cdn.example.com/api/asset/abc123");
    }

    @Test
    @DisplayName("프로필 이미지가 없는 주인은 null 로 내려온다")
    void keepsNullProfileImage() {
        Users user = persistUserWithDoor(null);

        Door door = detached(doorRepository.findByUserId(user.getId()).orElseThrow());

        assertThat(door.getUser().getImage()).isNull();
    }
}
