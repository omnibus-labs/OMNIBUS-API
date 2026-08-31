package umonaz.omnibus.relation.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.querydsl.jpa.JPQLTemplates;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import umonaz.omnibus.relation.domain.model.Relation;
import umonaz.omnibus.relation.domain.model.constant.Status;
import umonaz.omnibus.relation.domain.policy.RelationRequestPolicy;
import umonaz.omnibus.relation.domain.projection.relation.RelationTargetUserResponse;
import umonaz.omnibus.relation.repository.RelationRepository;
import umonaz.omnibus.relation.repository.RelationRepositoryTestConfig;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
// 부트 설정은 relation 테스트끼리 공유한다. 패키지가 달라 자동 탐색으로는 잡히지 않아 직접 지정한다.
@ContextConfiguration(classes = RelationRepositoryTestConfig.class)
@DisplayName("RelationJpaLoader — 보낸 인연 요청 목록")
class RelationSentLoaderTest {

    private static final int TTL_DAYS = 30;

    @Autowired
    private RelationRepository relationRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EntityManager em;

    private RelationJpaLoader relationJpaLoader;

    private Users sender;

    private int sequence = 0;

    @BeforeEach
    void setUp() {
        relationJpaLoader = new RelationJpaLoader(
                relationRepository,
                new JPAQueryFactory(JPQLTemplates.DEFAULT, em),
                new RelationRequestPolicy(TTL_DAYS, 3));

        sender = persistUser("요청을_보낸_사람");
    }

    @Test
    @DisplayName("대기중인 요청과 수락된 요청이 함께 남고 상태로 구분된다")
    void 대기중과_수락된_요청이_함께_남는다() {
        Users pendingTarget = persistUser("아직_응답하지_않은_상대");
        Users acceptedTarget = persistUser("수락한_상대");
        persistRelation(sender, pendingTarget, Status.PENDING);
        persistRelation(sender, acceptedTarget, Status.ACCEPTED);

        Page<RelationTargetUserResponse> sent = loadSent();

        assertThat(sent.getTotalElements()).isEqualTo(2);
        assertThat(sent.getContent())
                .extracting(
                        response -> response.getRequesterResponse().getUserId(), RelationTargetUserResponse::getStatus)
                .containsExactlyInAnyOrder(
                        tuple(pendingTarget.getId().toString(), "pending"),
                        tuple(acceptedTarget.getId().toString(), "accepted"));
    }

    @Test
    @DisplayName("사용자가 숨긴 요청은 대기중이든 수락됐든 목록에서 빠진다")
    void 숨긴_요청은_빠진다() {
        Relation dismissedPending = persistRelation(sender, persistUser("숨긴_대기중_상대"), Status.PENDING);
        Relation dismissedAccepted = persistRelation(sender, persistUser("숨긴_수락_상대"), Status.ACCEPTED);
        dismiss(dismissedPending);
        dismiss(dismissedAccepted);

        Page<RelationTargetUserResponse> sent = loadSent();

        assertThat(sent.getContent()).isEmpty();
        assertThat(sent.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("거절되거나 만료된 요청은 목록에서 빠진다")
    void 거절되거나_만료된_요청은_빠진다() {
        persistRelation(sender, persistUser("거절한_상대"), Status.REJECTED);
        persistRelation(sender, persistUser("만료된_상대"), Status.EXPIRED);

        Page<RelationTargetUserResponse> sent = loadSent();

        assertThat(sent.getContent()).isEmpty();
        assertThat(sent.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("보관 기간은 대기중인 요청에만 적용되어, 오래된 수락 요청은 그대로 남는다")
    void 보관_기간은_대기중인_요청에만_적용된다() {
        Users overduePendingTarget = persistUser("응답이_없는_상대");
        Users oldAcceptedTarget = persistUser("오래전_수락한_상대");
        backdate(persistRelation(sender, overduePendingTarget, Status.PENDING), TTL_DAYS + 1);
        backdate(persistRelation(sender, oldAcceptedTarget, Status.ACCEPTED), TTL_DAYS + 1);

        Page<RelationTargetUserResponse> sent = loadSent();

        assertThat(sent.getTotalElements()).isEqualTo(1);
        assertThat(sent.getContent())
                .extracting(response -> response.getRequesterResponse().getUserId())
                .containsExactly(oldAcceptedTarget.getId().toString());
    }

    @Test
    @DisplayName("내가 받은 요청은 상대가 수락해도 내 보낸 요청 목록에 잡히지 않는다")
    void 받은_요청은_보낸_목록에_잡히지_않는다() {
        persistRelation(persistUser("나에게_신청한_사람"), sender, Status.ACCEPTED);

        Page<RelationTargetUserResponse> sent = loadSent();

        assertThat(sent.getContent()).isEmpty();
    }

    private Page<RelationTargetUserResponse> loadSent() {
        entityManager.flush();
        entityManager.clear();
        return relationJpaLoader.loadByUserIdAndPeddingWithSent(PageRequest.of(0, 10), sender.getId());
    }

    private Users persistUser(final String name) {
        Users user = entityManager.persist(Users.builder()
                .name(name)
                .userCode("CODE-" + UUID.randomUUID().toString().substring(0, 8))
                .phoneNumber("010%08d".formatted(sequence++))
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .build());
        entityManager.flush();
        return user;
    }

    private Relation persistRelation(final Users owner, final Users target, final Status status) {
        Relation relation = entityManager.persist(Relation.builder()
                .user(owner)
                .relationUser(target)
                .status(status)
                .build());
        entityManager.flush();
        return relation;
    }

    private void dismiss(final Relation relation) {
        relation.dismiss();
        entityManager.persist(relation);
        entityManager.flush();
    }

    /** 생성 시각은 감사(auditing)가 채우고 수정 대상이 아니므로, 보관 기간 경계는 벌크 update 로 만든다. */
    private void backdate(final Relation relation, final int daysAgo) {
        em.createQuery("update Relation r set r.createdAt = :createdAt where r.id = :id")
                .setParameter("createdAt", Timestamp.from(Instant.now().minus(daysAgo, ChronoUnit.DAYS)))
                .setParameter("id", relation.getId())
                .executeUpdate();
        entityManager.clear();
    }
}
