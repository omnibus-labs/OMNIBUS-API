package umonaz.omnibus.users.repository;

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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import umonaz.omnibus.userblock.rdb.entity.UserBlock;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("UserRepository — 피드 후보에서 차단 사용자 제외")
class UserFeedBlockRepositoryTest {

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

    private Users viewer;
    private Users blockedByViewer;
    private Users blockerOfViewer;
    private Users stranger;

    @BeforeEach
    void setUp() {
        viewer = persistUser("뷰어");
        blockedByViewer = persistUser("뷰어가 차단한 사람");
        blockerOfViewer = persistUser("뷰어를 차단한 사람");
        stranger = persistUser("제3자");

        entityManager.persist(UserBlock.of(viewer, blockedByViewer));
        entityManager.persist(UserBlock.of(blockerOfViewer, viewer));

        entityManager.flush();
        entityManager.clear();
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

    private List<UUID> feedCandidateIds() {
        Page<Users> page = userRepository.findFeedCandidates(viewer.getId(), PageRequest.of(0, 10));
        return page.getContent().stream().map(Users::getId).toList();
    }

    @Test
    @DisplayName("내가 차단한 사용자는 피드에 뜨지 않는다")
    void excludesUsersIBlocked() {
        assertThat(feedCandidateIds()).doesNotContain(blockedByViewer.getId());
    }

    @Test
    @DisplayName("나를 차단한 사용자도 피드에 뜨지 않는다")
    void excludesUsersWhoBlockedMe() {
        // 차단 행은 한 방향이지만 피드는 양방향으로 가린다. 차단당한 쪽 피드에 상대가 남으면
        // 방문·노크 같은 접촉이 그대로 살아 있어 차단이 막으려던 것이 남는다.
        assertThat(feedCandidateIds()).doesNotContain(blockerOfViewer.getId());
    }

    @Test
    @DisplayName("본인은 피드에 뜨지 않는다")
    void excludesSelf() {
        assertThat(feedCandidateIds()).doesNotContain(viewer.getId());
    }

    @Test
    @DisplayName("차단과 무관한 사용자는 그대로 남는다")
    void keepsUnrelatedUsers() {
        assertThat(feedCandidateIds()).containsExactly(stranger.getId());
    }

    @Test
    @DisplayName("차단을 지우면 다시 피드에 뜬다")
    void restoresAfterUnblock() {
        UserBlock block = entityManager
                .getEntityManager()
                .createQuery(
                        "select userBlock from UserBlock userBlock where userBlock.blocker.id = :blockerUserId",
                        UserBlock.class)
                .setParameter("blockerUserId", viewer.getId())
                .getSingleResult();
        entityManager.remove(block);
        entityManager.flush();
        entityManager.clear();

        assertThat(feedCandidateIds()).contains(blockedByViewer.getId());
    }

    @Test
    @DisplayName("전체 건수도 차단을 제외하고 센다")
    void countExcludesBlocked() {
        Page<Users> page = userRepository.findFeedCandidates(viewer.getId(), PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
    }
}
