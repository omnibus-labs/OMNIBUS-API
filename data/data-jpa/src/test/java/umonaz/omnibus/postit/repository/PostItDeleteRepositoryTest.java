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
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("PostItRepository — 삭제 권한(findDeletableById) 과 연관 행 정리")
class PostItDeleteRepositoryTest {

    @Autowired
    private PostItRepository postItRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Users doorOwner;
    private Users author;
    private Users stranger;
    private Door door;
    private PostIt activePostIt;
    private PostIt archivedPostIt;

    @BeforeEach
    void setUp() {
        author = persistUser("작성자");
        stranger = persistUser("제3자");

        // Door.user 는 mappedBy(역방향)이라 FK 는 users.door_id 에 있다. 문 주인은 Users 쪽에 문을 달아 저장한다.
        door = entityManager.persist(Door.builder().build());
        doorOwner = entityManager.persist(newUser("문주인").toBuilder().door(door).build());

        activePostIt = persistPostIt("활성", Status.ACTIVE);
        archivedPostIt = persistPostIt("보관됨", Status.ARCHIVED);

        entityManager.flush();
        entityManager.clear();
    }

    @Nested
    @DisplayName("삭제 대상 조회")
    class FindDeletableById {

        @Test
        @DisplayName("문 주인은 자기 문에 붙은 남의 포스트잇을 삭제 대상으로 조회한다")
        void doorOwnerCanTargetOthersPostIt() {
            assertThat(postItRepository.findDeletableById(activePostIt.getId(), doorOwner.getId()))
                    .isPresent();
        }

        @Test
        @DisplayName("작성자는 남의 문에 붙인 자기 포스트잇을 삭제 대상으로 조회한다")
        void authorCanTargetOwnPostIt() {
            assertThat(postItRepository.findDeletableById(activePostIt.getId(), author.getId()))
                    .isPresent();
        }

        @Test
        @DisplayName("제3자에게는 삭제 대상이 비어 돌아온다")
        void strangerGetsEmpty() {
            // 권한 없음을 별도 코드로 알리지 않는다. 비어 돌아와야 호출부가 미존재(postIt-001)로 끝낸다.
            assertThat(postItRepository.findDeletableById(activePostIt.getId(), stranger.getId()))
                    .isEmpty();
        }

        @Test
        @DisplayName("보관된 포스트잇도 삭제 대상으로 조회된다")
        void archivedPostItIsDeletable() {
            assertThat(postItRepository.findDeletableById(archivedPostIt.getId(), doorOwner.getId()))
                    .isPresent();
        }

        @Test
        @DisplayName("문에 연결된 사용자가 없어도 작성자 조회는 사라지지 않는다")
        void authorSurvivesWhenDoorHasNoOwnerUser() {
            // 문 주인 판별을 postIt.ownerDoor.user 경로로 쓰면 암묵적 INNER JOIN 때문에
            // 문에 연결된 사용자가 없을 때 작성자 본인 요청까지 통째로 사라진다. 그 회귀를 막는다.
            Door orphanDoor = entityManager.persist(Door.builder().build());
            PostIt orphanPostIt = entityManager.persist(PostIt.builder()
                    .message("주인 없는 문의 포스트잇")
                    .color(Color.BLUE)
                    .ownerDoor(orphanDoor)
                    .authorUser(author)
                    .build());
            entityManager.flush();
            entityManager.clear();

            assertThat(postItRepository.findDeletableById(orphanPostIt.getId(), author.getId()))
                    .isPresent();
        }
    }

    @Nested
    @DisplayName("삭제 실행")
    class Delete {

        @Test
        @DisplayName("포스트잇을 지우면 마스킹 구간(postit_hidden_range) 행도 함께 사라진다")
        void deleteRemovesHiddenRangeRows() {
            // 벌크 JPQL 삭제는 @ElementCollection 자식 행을 남겨 FK 제약에 걸린다.
            // 엔티티 삭제(em.remove) 경로여야 부모·자식이 함께 지워진다.
            PostIt masked = persistMaskedPostIt();
            entityManager.flush();
            entityManager.clear();

            postItRepository.delete(postItRepository
                    .findDeletableById(masked.getId(), doorOwner.getId())
                    .orElseThrow());
            entityManager.flush();
            entityManager.clear();

            assertThat(postItRepository.findById(masked.getId())).isEmpty();
            assertThat(hiddenRangeRowCount(masked.getId())).isZero();
        }

        @Test
        @DisplayName("삭제한 포스트잇은 문 목록 조회에서 바로 빠진다")
        void deletedPostItDisappearsFromDoorList() {
            postItRepository.delete(postItRepository
                    .findDeletableById(activePostIt.getId(), doorOwner.getId())
                    .orElseThrow());
            entityManager.flush();
            entityManager.clear();

            assertThat(postItRepository.findVisibleByOwnerDoorId(door.getId(), doorOwner.getId()))
                    .extracting(PostIt::getId)
                    .containsExactly(archivedPostIt.getId());
        }
    }

    @Nested
    @DisplayName("작성자 일괄 삭제(계정 탈퇴 경로)")
    class DeleteAllByAuthor {

        @Test
        @DisplayName("작성자의 포스트잇을 일괄 삭제해도 마스킹 구간 행이 남지 않는다")
        void deleteAllByAuthor_removesHiddenRangeRows() {
            // 벌크 JPQL 로 되돌리면 자식 행이 남아 탈퇴가 FK 제약(MySQL 1451)에서 통째로 실패한다.
            PostIt masked = persistMaskedPostIt();
            entityManager.flush();
            entityManager.clear();

            postItRepository.deleteAllByAuthorUser_Id(author.getId());
            entityManager.flush();
            entityManager.clear();

            assertThat(postItRepository.findById(masked.getId())).isEmpty();
            assertThat(hiddenRangeRowCount(masked.getId())).isZero();
        }

        @Test
        @DisplayName("다른 사람이 쓴 포스트잇은 남는다")
        void deleteAllByAuthor_keepsOtherAuthorsPostIt() {
            PostIt byStranger = entityManager.persist(PostIt.builder()
                    .message("제3자가 쓴 포스트잇")
                    .color(Color.BLUE)
                    .ownerDoor(door)
                    .authorUser(stranger)
                    .build());
            entityManager.flush();
            entityManager.clear();

            postItRepository.deleteAllByAuthorUser_Id(author.getId());
            entityManager.flush();
            entityManager.clear();

            assertThat(postItRepository.findById(byStranger.getId())).isPresent();
        }
    }

    private PostIt persistMaskedPostIt() {
        return entityManager.persist(PostIt.builder()
                .message("가릴 구간이 있는 포스트잇")
                .color(Color.PINK)
                .ownerDoor(door)
                .authorUser(author)
                .hiddenRanges(List.of(HiddenRange.builder().start(0).end(3).build()))
                .build());
    }

    private long hiddenRangeRowCount(final UUID postItId) {
        return ((Number) entityManager
                        .getEntityManager()
                        .createNativeQuery("select count(*) from omnibus.postit_hidden_range where postit_id = ?1")
                        .setParameter(1, postItId)
                        .getSingleResult())
                .longValue();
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

    private PostIt persistPostIt(final String message, final Status status) {
        return entityManager.persist(PostIt.builder()
                .message(message)
                .color(Color.PINK)
                .ownerDoor(door)
                .authorUser(author)
                .status(status)
                .build());
    }
}
