package umonaz.omnibus.door.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.hibernate.Hibernate;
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

@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("DoorRepository — 문에 붙은 낙서 PNG")
class DoorDoodleImageRepositoryTest {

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

    private Asset persistDoodleImage() {
        return entityManager.persist(Asset.builder()
                .contentType("image/png")
                .assetType(AssetType.SERVICE)
                .fileName(UUID.randomUUID() + ".png")
                .encryptFileName(UUID.randomUUID().toString())
                .fullURI("http://localhost:8808/api/asset/" + UUID.randomUUID())
                .uploaderId(UUID.randomUUID())
                .fileSize(30L * 1024)
                .build());
    }

    private Users persistUserWithDoor(final Asset doodleImage) {
        Users user = entityManager.persist(Users.builder()
                .name("문주인")
                .userCode("CODE-" + UUID.randomUUID().toString().substring(0, 8))
                .phoneNumber("010%08d".formatted(sequence++))
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .build()
                .setRelationShip(Door.builder().doodleImage(doodleImage).build()));
        entityManager.flush();
        entityManager.clear();
        return user;
    }

    @Test
    @DisplayName("문 단건 조회가 낙서 자산을 함께 읽어 온다")
    void findWithDetailsById_낙서_자산을_함께_읽는다() {
        Users user = persistUserWithDoor(persistDoodleImage());
        UUID doorId = user.getDoor().getId();
        entityManager.clear();

        Door found = doorRepository.findWithDetailsById(doorId).orElseThrow();
        entityManager.clear();

        assertThat(Hibernate.isInitialized(found.getDoodleImage())).isTrue();
        assertThat(found.getDoodleImage().getFullURI()).startsWith("http://localhost:8808/api/asset/");
    }

    @Test
    @DisplayName("사용자 기준 문 조회도 같은 범위를 읽는다")
    void findByUserId_낙서_자산을_함께_읽는다() {
        Users user = persistUserWithDoor(persistDoodleImage());
        entityManager.clear();

        Door found = doorRepository.findByUserId(user.getId()).orElseThrow();
        entityManager.clear();

        assertThat(Hibernate.isInitialized(found.getDoodleImage())).isTrue();
        assertThat(found.getDoodleImage().getFullURI()).startsWith("http://localhost:8808/api/asset/");
    }

    @Test
    @DisplayName("낙서로 쓰이고 있는 자산은 참조 중으로 잡힌다")
    void existsByDoodleImage_쓰이는_자산은_참조로_잡힌다() {
        Asset doodleImage = persistDoodleImage();
        persistUserWithDoor(doodleImage);

        assertThat(doorRepository.existsByDoodleImage_Id(doodleImage.getId())).isTrue();
    }

    @Test
    @DisplayName("어느 문도 쓰지 않는 자산은 참조로 잡히지 않는다")
    void existsByDoodleImage_쓰이지_않는_자산은_참조가_아니다() {
        Asset orphan = persistDoodleImage();
        persistUserWithDoor(persistDoodleImage());

        assertThat(doorRepository.existsByDoodleImage_Id(orphan.getId())).isFalse();
    }

    @Test
    @DisplayName("낙서가 없는 문은 doodleImage 가 null 이다")
    void 낙서가_없으면_null_이다() {
        Users user = persistUserWithDoor(null);
        entityManager.clear();

        assertThat(doorRepository
                        .findWithDetailsById(user.getDoor().getId())
                        .orElseThrow()
                        .getDoodleImage())
                .isNull();
    }
}
