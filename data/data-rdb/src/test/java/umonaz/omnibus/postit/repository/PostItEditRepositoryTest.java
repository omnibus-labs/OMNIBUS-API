package umonaz.omnibus.postit.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.constant.Status;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.HiddenRange;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("PostItRepository — 수정 권한(findEditableById)")
class PostItEditRepositoryTest {

    @Autowired
    private PostItRepository postItRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Users doorOwner;
    private Users author;
    private Users stranger;
    private Door door;
    private PostIt postIt;

    @BeforeEach
    void setUp() {
        author = persistUser("작성자");
        stranger = persistUser("제3자");

        // Door.user 는 mappedBy(역방향)이라 FK 는 users.door_id 에 있다. 문 주인은 Users 쪽에 문을 달아 저장한다.
        door = entityManager.persist(Door.builder().build());
        doorOwner = entityManager.persist(newUser("문주인").toBuilder().door(door).build());

        postIt = entityManager.persist(PostIt.builder()
                .message("원본 내용")
                .color(Color.PINK)
                .ownerDoor(door)
                .authorUser(author)
                .position(Position.builder().dx(0.1).dy(0.2).build())
                .hiddenRanges(List.of(HiddenRange.builder().start(0).end(3).build()))
                .build());

        entityManager.flush();
        entityManager.clear();
    }

    @Nested
    @DisplayName("권한 판정")
    class Permission {

        @Test
        @DisplayName("문 주인은 자기 문에 붙은 남의 포스트잇을 수정 대상으로 조회한다")
        void 문주인_조회가능() {
            assertThat(postItRepository.findEditableById(postIt.getId(), doorOwner.getId()))
                    .isPresent();
        }

        @Test
        @DisplayName("작성자는 남의 문에 붙인 자기 포스트잇을 수정 대상으로 조회한다")
        void 작성자_조회가능() {
            assertThat(postItRepository.findEditableById(postIt.getId(), author.getId()))
                    .isPresent();
        }

        @Test
        @DisplayName("제3자는 빈 값이다 — 호출부가 「없음」(postIt-001)으로 끝낸다")
        void 제3자_빈값() {
            assertThat(postItRepository.findEditableById(postIt.getId(), stranger.getId()))
                    .isEmpty();
        }

        @Test
        @DisplayName("보관된 포스트잇도 수정 대상이다 — status 를 걸지 않는다")
        void 보관됨도_조회가능() {
            PostIt archived = entityManager.persist(PostIt.builder()
                    .message("보관된 포스트잇")
                    .color(Color.BLUE)
                    .ownerDoor(door)
                    .authorUser(author)
                    .status(Status.ARCHIVED)
                    .build());
            entityManager.flush();
            entityManager.clear();

            assertThat(postItRepository.findEditableById(archived.getId(), doorOwner.getId()))
                    .isPresent();
        }

        @Test
        @DisplayName("문에 연결된 사용자가 없어도 작성자 조회는 살아 있다")
        void 문주인_없는_문의_작성자() {
            // 문 주인 판별에 ownerDoor.user(역방향) 경로를 쓰면 암묵적 INNER JOIN 이 걸려
            // 문에 연결된 사용자가 없을 때 결과가 통째로 사라진다. FK 를 직접 보는 EXISTS 라 그렇지 않다.
            Door orphanDoor = entityManager.persist(Door.builder().build());
            PostIt orphan = entityManager.persist(PostIt.builder()
                    .message("주인 없는 문의 포스트잇")
                    .color(Color.GREEN)
                    .ownerDoor(orphanDoor)
                    .authorUser(author)
                    .build());
            entityManager.flush();
            entityManager.clear();

            assertThat(postItRepository.findEditableById(orphan.getId(), author.getId()))
                    .isPresent();
        }
    }

    @Test
    @DisplayName("응답에 필요한 연관을 함께 읽는다 — open-in-view 가 꺼져 있어 응답 시점에는 세션이 없다")
    void 응답용_연관까지_함께읽는다() {
        PostIt found = postItRepository
                .findEditableById(postIt.getId(), doorOwner.getId())
                .orElseThrow();

        entityManager.getEntityManager().detach(found);

        assertThat(found.getOwnerDoor().getId()).isEqualTo(door.getId());
        assertThat(found.getAuthorUser().getName()).isEqualTo("작성자");
        assertThat(found.getHiddenRanges()).hasSize(1);
        assertThat(found.getPosition().getDx()).isEqualTo(0.1);
    }

    private Users persistUser(final String name) {
        return entityManager.persist(newUser(name));
    }

    private static Users newUser(final String name) {
        return Users.builder()
                .name(name)
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .build();
    }
}
