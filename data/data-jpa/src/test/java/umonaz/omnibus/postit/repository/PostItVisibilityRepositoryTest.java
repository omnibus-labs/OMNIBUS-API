package umonaz.omnibus.postit.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("PostItRepository — 공개 범위(visibleToPublic) 조회 필터")
class PostItVisibilityRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private PostItRepository postItRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Users doorOwner;
    private Users author;
    private Users stranger;
    private Door door;
    private PostIt publicPostIt;
    private PostIt ownerOnlyPostIt;

    @BeforeEach
    void setUp() {
        author = persistUser("작성자");
        stranger = persistUser("제3자");

        // Door.user 는 mappedBy(역방향)이라 FK 는 users.door_id 에 있다. 문 주인은 Users 쪽에 문을 달아 저장한다.
        door = entityManager.persist(Door.builder().build());
        doorOwner = entityManager.persist(newUser("문주인").toBuilder().door(door).build());

        publicPostIt = persistPostIt("전체 공개", true);
        ownerOnlyPostIt = persistPostIt("문 주인에게만 공개", false);

        entityManager.flush();
        entityManager.clear();
    }

    private Users newUser(final String name) {
        return Users.builder()
                .name(name)
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .userCode(UUID.randomUUID().toString().substring(0, 8))
                .build();
    }

    private Users persistUser(final String name) {
        return entityManager.persist(newUser(name));
    }

    private PostIt persistPostIt(final String message, final boolean visibleToPublic) {
        return entityManager.persist(PostIt.builder()
                .message(message)
                .color(Color.PINK)
                .ownerDoor(door)
                .authorUser(author)
                .visibleToPublic(visibleToPublic)
                .build());
    }

    @Nested
    @DisplayName("문 포스트잇 목록 조회")
    class FindVisibleByOwnerDoorId {

        @Test
        @DisplayName("제3자에게는 전체 공개 포스트잇만 보인다")
        void strangerSeesOnlyPublic() {
            List<PostIt> result = postItRepository.findVisibleByOwnerDoorId(door.getId(), stranger.getId());

            assertThat(result).extracting(PostIt::getId).containsExactly(publicPostIt.getId());
        }

        @Test
        @DisplayName("문 주인에게는 비공개 포스트잇도 보인다")
        void doorOwnerSeesAll() {
            List<PostIt> result = postItRepository.findVisibleByOwnerDoorId(door.getId(), doorOwner.getId());

            assertThat(result)
                    .extracting(PostIt::getId)
                    .containsExactlyInAnyOrder(publicPostIt.getId(), ownerOnlyPostIt.getId());
        }

        @Test
        @DisplayName("작성자에게는 자신이 쓴 비공개 포스트잇도 보인다")
        void authorSeesOwnOwnerOnly() {
            List<PostIt> result = postItRepository.findVisibleByOwnerDoorId(door.getId(), author.getId());

            assertThat(result)
                    .extracting(PostIt::getId)
                    .containsExactlyInAnyOrder(publicPostIt.getId(), ownerOnlyPostIt.getId());
        }

        @Test
        @DisplayName("문에 연결된 사용자가 없어도 전체 공개 포스트잇은 사라지지 않는다")
        void publicPostItSurvivesWhenDoorHasNoOwnerUser() {
            // 문 주인 판별을 postIt.ownerDoor.user 경로로 쓰면 암묵적 INNER JOIN 때문에
            // 문에 연결된 사용자가 없을 때 전체 공개 포스트잇까지 통째로 사라진다. 그 회귀를 막는다.
            Door orphanDoor = entityManager.persist(Door.builder().build());
            PostIt orphanPublic = entityManager.persist(PostIt.builder()
                    .message("주인 없는 문의 전체 공개")
                    .color(Color.BLUE)
                    .ownerDoor(orphanDoor)
                    .authorUser(author)
                    .visibleToPublic(true)
                    .build());
            entityManager.flush();
            entityManager.clear();

            List<PostIt> result = postItRepository.findVisibleByOwnerDoorId(orphanDoor.getId(), stranger.getId());

            assertThat(result).extracting(PostIt::getId).containsExactly(orphanPublic.getId());
        }
    }

    @Nested
    @DisplayName("포스트잇 단건 조회")
    class FindVisibleById {

        @Test
        @DisplayName("제3자는 비공개 포스트잇을 조회할 수 없다")
        void strangerCannotReadOwnerOnly() {
            assertThat(postItRepository.findVisibleById(ownerOnlyPostIt.getId(), stranger.getId()))
                    .isEmpty();
        }

        @Test
        @DisplayName("제3자도 전체 공개 포스트잇은 조회할 수 있다")
        void strangerCanReadPublic() {
            assertThat(postItRepository.findVisibleById(publicPostIt.getId(), stranger.getId()))
                    .isPresent();
        }

        @Test
        @DisplayName("문 주인은 비공개 포스트잇을 조회할 수 있다")
        void doorOwnerCanReadOwnerOnly() {
            assertThat(postItRepository.findVisibleById(ownerOnlyPostIt.getId(), doorOwner.getId()))
                    .isPresent();
        }

        @Test
        @DisplayName("작성자는 자신이 쓴 비공개 포스트잇을 조회할 수 있다")
        void authorCanReadOwnOwnerOnly() {
            assertThat(postItRepository.findVisibleById(ownerOnlyPostIt.getId(), author.getId()))
                    .isPresent();
        }
    }
}
