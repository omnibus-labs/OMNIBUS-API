package umonaz.omnibus.relation.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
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
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("RelationRepository — 후보 사용자들 중 인연인 상대 일괄 조회")
class RelationAcceptedPartnerRepositoryTest {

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

    private Users viewer;
    private Users owner;
    private Users target;
    private Users pendingTarget;
    private Users stranger;

    @BeforeEach
    void setUp() {
        viewer = persistUser("뷰어");
        owner = persistUser("뷰어에게_신청한_사람");
        target = persistUser("뷰어가_신청한_사람");
        pendingTarget = persistUser("대기중인_상대");
        stranger = persistUser("남");

        // 수락된 인연은 방향별 두 행으로 저장된다. 어느 쪽 행만 잡혀도 상대방으로 정규화되어야 한다.
        persistRelation(owner, viewer, Status.ACCEPTED);
        persistRelation(viewer, target, Status.ACCEPTED);
        persistRelation(viewer, pendingTarget, Status.PENDING);
        persistRelation(stranger, target, Status.ACCEPTED);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("뷰어가 신청한 쪽과 받은 쪽 모두 상대방 id 로 돌아온다")
    void 양방향_모두_상대방_id로_정규화된다() {
        List<UUID> partners = relationRepository.findAcceptedPartnerIdsIn(
                Status.ACCEPTED, viewer.getId(), List.of(owner.getId(), target.getId()));

        assertThat(partners).containsExactlyInAnyOrder(owner.getId(), target.getId());
    }

    @Test
    @DisplayName("신청 대기(pending)는 인연이 아니라 빠진다")
    void pending은_제외된다() {
        List<UUID> partners = relationRepository.findAcceptedPartnerIdsIn(
                Status.ACCEPTED, viewer.getId(), List.of(pendingTarget.getId()));

        assertThat(partners).isEmpty();
    }

    @Test
    @DisplayName("뷰어가 끼지 않은 남들끼리의 인연은 잡히지 않는다")
    void 제3자끼리의_인연은_제외된다() {
        List<UUID> partners =
                relationRepository.findAcceptedPartnerIdsIn(Status.ACCEPTED, viewer.getId(), List.of(stranger.getId()));

        assertThat(partners).isEmpty();
    }

    @Test
    @DisplayName("후보에 없는 인연은 돌려주지 않는다 — 페이지에 실린 사람만 판단한다")
    void 후보_밖의_인연은_돌려주지_않는다() {
        List<UUID> partners =
                relationRepository.findAcceptedPartnerIdsIn(Status.ACCEPTED, viewer.getId(), List.of(target.getId()));

        assertThat(partners).containsExactly(target.getId());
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
