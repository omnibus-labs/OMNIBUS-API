package umonaz.omnibus.postit.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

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
import umonaz.omnibus.postit.domain.command.PostItCommand;
import umonaz.omnibus.postit.domain.command.param.HiddenRangeParam;
import umonaz.omnibus.postit.domain.command.param.PositionParam;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.postit.domain.model.vo.HiddenRange;
import umonaz.omnibus.postit.domain.model.vo.Position;
import umonaz.omnibus.postit.repository.PostItRepository;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

/**
 * 본문 가림 구간(hiddenRanges)이 수정으로 실제 DB 까지 반영되는지 확인한다.
 *
 * <p>매퍼만 단위로 보면 알 수 없는 것이 하나 있다. hiddenRanges 는 {@code @ElementCollection} 이라
 * 컬렉션 인스턴스를 통째로 갈아끼우면 Hibernate 가 자식 행을 정리하지 못하는 경우가 있다. 실제로 flush
 * 까지 태워 자식 행 수를 세야 그 차이가 드러난다.
 */
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("PostItMapper.patchMap — 본문 가림 구간 수정")
class PostItHiddenRangePatchTest {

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

    private final PostItMapper mapper = new PostItMapperImpl();

    private UUID postItId;

    @BeforeEach
    void setUp() {
        Users author = entityManager.persist(newUser("작성자"));
        Door door = entityManager.persist(Door.builder().build());
        entityManager.persist(newUser("문주인").toBuilder().door(door).build());

        PostIt postIt = entityManager.persist(PostIt.builder()
                .message("여기 비밀이 하나 있어요")
                .color(Color.PINK)
                .ownerDoor(door)
                .authorUser(author)
                .position(Position.builder().dx(0.1).dy(0.2).build())
                .hiddenRanges(List.of(range(3, 6)))
                .build());

        postItId = postIt.getId();
        flushAndClear();
    }

    @Nested
    @DisplayName("보낸 값이 반영된다")
    class Applied {

        @Test
        @DisplayName("새 구간을 보내면 그것으로 바뀐다")
        void 구간_교체() {
            patch(command(List.of(range(0, 2), range(8, 11))));

            assertThat(reload().getHiddenRanges())
                    .extracting(HiddenRange::getStart, HiddenRange::getEnd)
                    .containsExactlyInAnyOrder(tuple(0, 2), tuple(8, 11));
        }

        @Test
        @DisplayName("빈 목록을 보내면 가림이 전부 지워지고 자식 행도 남지 않는다")
        void 전부_지움() {
            patch(command(List.of()));

            assertThat(reload().getHiddenRanges()).isEmpty();
            assertThat(hiddenRangeRowCount()).isZero();
        }
    }

    @Nested
    @DisplayName("보내지 않으면 그대로 둔다")
    class Untouched {

        @Test
        @DisplayName("내용만 고치는 요청은 가림 구간을 지우지 않는다")
        void 내용만_수정() {
            patch(PostItCommand.builder().message("고친 내용").build());

            PostIt reloaded = reload();
            assertThat(reloaded.getMessage()).isEqualTo("고친 내용");
            assertThat(reloaded.getHiddenRanges())
                    .extracting(HiddenRange::getStart, HiddenRange::getEnd)
                    .containsExactly(tuple(3, 6));
        }

        @Test
        @DisplayName("아무것도 담기지 않은 요청도 가림 구간을 건드리지 않는다")
        void 빈_요청() {
            patch(PostItCommand.builder().build());

            assertThat(reload().getHiddenRanges()).hasSize(1);
        }
    }

    @Test
    @DisplayName("위치는 이 경로로 바뀌지 않는다 — 문 주인만 moveTo 로 옮긴다")
    void 위치는_바뀌지_않는다() {
        patch(PostItCommand.builder()
                .positionParam(PositionParam.builder().dx(0.9).dy(0.9).build())
                .build());

        assertThat(reload().getPosition().getDx()).isEqualTo(0.1);
    }

    private void patch(final PostItCommand command) {
        mapper.patchMap(entityManager.find(PostIt.class, postItId), command);
        flushAndClear();
    }

    private PostIt reload() {
        return postItRepository.findById(postItId).orElseThrow();
    }

    /** 가림 구간 자식 행 수. 컬렉션을 비웠을 때 행까지 지워지는지 보려면 엔티티가 아니라 테이블을 세야 한다. */
    private long hiddenRangeRowCount() {
        Number count = (Number) entityManager
                .getEntityManager()
                .createNativeQuery("select count(*) from omnibus.postit_hidden_range where postit_id = ?1")
                .setParameter(1, postItId)
                .getSingleResult();
        return count.longValue();
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private static HiddenRange range(final int start, final int end) {
        return HiddenRange.builder().start(start).end(end).build();
    }

    private static PostItCommand command(final List<HiddenRange> ranges) {
        return PostItCommand.builder()
                .hiddenRangeParams(ranges.stream()
                        .map(range -> HiddenRangeParam.builder()
                                .start(range.getStart())
                                .end(range.getEnd())
                                .build())
                        .toList())
                .build();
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
