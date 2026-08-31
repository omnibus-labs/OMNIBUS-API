package umonaz.omnibus.users.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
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
@DisplayName("UserRepository — ID 목록 일괄 조회")
class UserBatchLoadRepositoryTest {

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

    private int sequence = 0;

    private Users persistUser(final String name, final Asset image) {
        Users user = entityManager.persist(Users.builder()
                .name(name)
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

    /** 조회 결과를 세션에서 떼어 낸다. 트랜잭션이 끝난 뒤 응답 DTO 를 만드는 시점과 같은 상태다. */
    private Users detached(final Users user) {
        entityManager.clear();
        return user;
    }

    @Test
    @DisplayName("세션이 닫힌 뒤에도 프로필 이미지를 읽을 수 있다")
    void initializesProfileImage() {
        // 프로필 이미지를 함께 읽지 않으면 여기서 LazyInitializationException 이 난다.
        // 포스트잇 생성 응답(PostItResponse)이 트랜잭션 밖에서 작성자 프로필 URL 을 읽다 500 으로 떨어지던 경로다.
        Users user = persistUser(
                "이미지있음",
                Asset.builder()
                        .fullURI("https://cdn/profile.png")
                        .contentType("image/png")
                        .assetType(AssetType.SERVICE)
                        .build());

        Users loaded = detached(userRepository.findByIdIn(List.of(user.getId())).getFirst());

        assertThat(loaded.getImage().getFullURI()).isEqualTo("https://cdn/profile.png");
    }

    @Test
    @DisplayName("프로필 이미지가 없는 사용자는 null 로 내려온다")
    void keepsNullProfileImage() {
        Users user = persistUser("이미지없음", null);

        Users loaded = detached(userRepository.findByIdIn(List.of(user.getId())).getFirst());

        assertThat(loaded.getImage()).isNull();
    }

    @Test
    @DisplayName("문도 함께 읽어 둔다")
    void initializesDoor() {
        Users user = persistUser("문있음", null);

        Users loaded = detached(userRepository.findByIdIn(List.of(user.getId())).getFirst());

        assertThat(loaded.getDoor().getId()).isNotNull();
    }
}
