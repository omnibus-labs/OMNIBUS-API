package umonaz.omnibus.relation.repository;

import static org.assertj.core.api.Assertions.assertThat;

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
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("RelationRepository — 인연 끊기 시 양방향 행 삭제")
class RelationDeleteRepositoryTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private RelationRepository relationRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Users userA;
    private Users userB;
    private Users stranger;

    // 인연 수락 시 만들어지는 방향별 두 행
    private Relation aToB;
    private Relation bToA;

    @BeforeEach
    void setUp() {
        userA = persistUser("사용자A");
        userB = persistUser("사용자B");
        stranger = persistUser("제3자");

        aToB = persistRelation(userA, userB, Status.ACCEPTED);
        bToA = persistRelation(userB, userA, Status.ACCEPTED);

        entityManager.flush();
        entityManager.clear();
    }

    @Nested
    @DisplayName("당사자 조회(findByIdAndParticipantId)")
    class FindByIdAndParticipantId {

        @Test
        @DisplayName("행의 owner 는 자기 관계로 조회한다")
        void ownerCanLoad() {
            assertThat(relationRepository.findByIdAndParticipantId(aToB.getId(), userA.getId()))
                    .isPresent();
        }

        @Test
        @DisplayName("행의 target 도 같은 행을 자기 관계로 조회한다")
        void targetCanLoad() {
            // 인연 목록(friendships)은 target 기준이라, 끊기 요청은 target 쪽 id 로도 들어온다.
            assertThat(relationRepository.findByIdAndParticipantId(aToB.getId(), userB.getId()))
                    .isPresent();
        }

        @Test
        @DisplayName("당사자가 아니면 비어 돌아온다")
        void strangerGetsEmpty() {
            assertThat(relationRepository.findByIdAndParticipantId(aToB.getId(), stranger.getId()))
                    .isEmpty();
        }
    }

    @Nested
    @DisplayName("양방향 삭제(deleteBetweenByStatus)")
    class DeleteBetweenByStatus {

        @Test
        @DisplayName("수락된 인연을 끊으면 방향별 두 행이 함께 사라진다")
        void deletesBothDirections() {
            int deleted = relationRepository.deleteBetweenByStatus(Status.ACCEPTED, userA.getId(), userB.getId());

            assertThat(deleted).isEqualTo(2);
            assertThat(relationRepository.findById(aToB.getId())).isEmpty();
            assertThat(relationRepository.findById(bToA.getId())).isEmpty();
        }

        @Test
        @DisplayName("인자 순서를 바꿔도 같은 pair 가 삭제된다")
        void argumentOrderDoesNotMatter() {
            assertThat(relationRepository.deleteBetweenByStatus(Status.ACCEPTED, userB.getId(), userA.getId()))
                    .isEqualTo(2);
            assertThat(relationRepository.findByUserIdAndRelationUserId(userA.getId(), userB.getId()))
                    .isEmpty();
        }

        @Test
        @DisplayName("같은 pair 라도 수락 전 상태의 행은 남는다")
        void keepsRowsInOtherStatus() {
            // 지난 요청 이력을 함께 지우면 재요청 횟수 제한(RELATION-007)이 초기화된다.
            Relation rejected = persistRelation(userA, userB, Status.REJECTED);
            entityManager.flush();
            entityManager.clear();

            relationRepository.deleteBetweenByStatus(Status.ACCEPTED, userA.getId(), userB.getId());

            assertThat(relationRepository.findById(rejected.getId())).isPresent();
        }

        @Test
        @DisplayName("다른 사용자와 맺은 인연은 건드리지 않는다")
        void keepsUnrelatedPairs() {
            Relation aToStranger = persistRelation(userA, stranger, Status.ACCEPTED);
            entityManager.flush();
            entityManager.clear();

            relationRepository.deleteBetweenByStatus(Status.ACCEPTED, userA.getId(), userB.getId());

            assertThat(relationRepository.findById(aToStranger.getId())).isPresent();
        }

        @Test
        @DisplayName("삭제 후에는 두 사용자 사이에 수락된 관계가 남지 않아 재신청을 막지 않는다")
        void reRequestIsNoLongerBlocked() {
            // 남은 ACCEPTED 행이 RELATION-002(이미 등록된 인연)의 원인이었다.
            relationRepository.deleteBetweenByStatus(Status.ACCEPTED, userA.getId(), userB.getId());

            assertThat(relationRepository.existsBetweenByStatus(Status.ACCEPTED, userA.getId(), userB.getId()))
                    .isFalse();
        }
    }

    private Relation persistRelation(final Users owner, final Users target, final Status status) {
        return entityManager.persist(Relation.builder()
                .user(owner)
                .relationUser(target)
                .status(status)
                .build());
    }

    private Users persistUser(final String name) {
        return entityManager.persist(Users.builder()
                .name(name)
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .userCode(UUID.randomUUID().toString().substring(0, 8))
                .build());
    }
}
