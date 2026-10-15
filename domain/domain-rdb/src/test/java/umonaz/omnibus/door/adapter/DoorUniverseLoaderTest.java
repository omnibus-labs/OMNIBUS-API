package umonaz.omnibus.door.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.querydsl.jpa.JPQLTemplates;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.util.Map;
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
import umonaz.omnibus.asset.domain.model.Asset;
import umonaz.omnibus.asset.domain.model.constant.AssetType;
import umonaz.omnibus.decoration.domain.model.Handle;
import umonaz.omnibus.decoration.domain.model.Paint;
import umonaz.omnibus.decoration.domain.model.Sign;
import umonaz.omnibus.decoration.domain.model.vo.HandleVariant;
import umonaz.omnibus.decoration.domain.model.vo.Position;
import umonaz.omnibus.door.domain.model.CurrentDoorDecoration;
import umonaz.omnibus.door.domain.model.CurrentSign;
import umonaz.omnibus.door.domain.model.Door;
import umonaz.omnibus.door.domain.model.constant.DoorSortBy;
import umonaz.omnibus.door.domain.model.vo.CurrentHandleSetting;
import umonaz.omnibus.door.domain.model.vo.CurrentPaintSetting;
import umonaz.omnibus.door.domain.model.vo.CurrentSignSetting;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

// 스키마는 H2 에서 엔티티 매핑으로 생성한다(ddl-auto=create-drop). Flyway 스크립트는 MySQL 전용이라 끈다.
@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("DoorJpaLoader — Universe 목록이 함께 읽는 범위")
class DoorUniverseLoaderTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "umonaz.omnibus")
    @EnableJpaRepositories(basePackages = "umonaz.omnibus")
    @EnableJpaAuditing
    static class TestConfig {}

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EntityManager em;

    private DoorJpaLoader doorJpaLoader;

    @BeforeEach
    void setUp() {
        doorJpaLoader = new DoorJpaLoader(new JPAQueryFactory(JPQLTemplates.DEFAULT, em));

        persistUserWithDecoratedDoor();
    }

    @Test
    @DisplayName("세션이 닫힌 뒤에도 페인트·손잡이·표찰의 이미지를 읽을 수 있다")
    void loadWithPageAndSort_initializesDecorationImages() {
        Door door = detached();

        CurrentDoorDecoration decoration = door.getCurrentDoorDecoration();
        assertThatCode(() -> {
                    assertThat(decoration.getPaint().getImage().getFullURI())
                            .isEqualTo("https://cdn.example.com/paint.png");
                    assertThat(decoration.getHandle().getImage().getFullURI())
                            .isEqualTo("https://cdn.example.com/handle.png");
                    assertThat(decoration.getHandle().getVariants())
                            .singleElement()
                            .extracting(variant -> variant.getImage().getFullURI())
                            .isEqualTo("https://cdn.example.com/handle_purple.png");
                    assertThat(decoration.getSigns())
                            .singleElement()
                            .extracting(currentSign ->
                                    currentSign.getSign().getImage().getFullURI())
                            .isEqualTo("https://cdn.example.com/sign.png");
                })
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("손잡이 layout 은 문 주인이 저장한 값으로 실린다")
    void loadWithPageAndSort_keepsSavedHandleLayout() {
        assertThat(detached()
                        .getCurrentDoorDecoration()
                        .getCurrentHandleSettings()
                        .getSettings())
                .containsEntry("size", Map.of("width", 0.12));
    }

    @Test
    @DisplayName("주인(users)이 없는 고아 문은 목록과 개수에서 빠진다")
    void loadWithPageAndSort_excludesOrphanDoor() {
        // 어느 사용자도 door_id 로 가리키지 않는 문. 한 건만 섞여도 응답 조립에서 NPE 가 나 Universe 가 500 이 됐다.
        Door orphan = entityManager.persist(Door.builder().build());
        entityManager.flush();
        entityManager.clear();

        Page<Door> page = doorJpaLoader.loadWithPageAndSort(PageRequest.of(0, 10), DoorSortBy.LASTED);

        assertThat(page.getContent()).extracting(Door::getId).doesNotContain(orphan.getId());
        assertThat(page.getContent()).singleElement().satisfies(door -> assertThat(door.getUser())
                .isNotNull());
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("고아 문이 페이지 칸을 차지하지 않는다")
    void loadWithPageAndSort_orphanDoesNotTakePageSlot() {
        // id 조회에서 거르지 않고 응답에서만 빼면, 고아 문이 페이지 칸을 차지해 노드가 pageSize 보다 적게 내려간다.
        entityManager.persist(Door.builder().build());
        entityManager.flush();
        entityManager.clear();

        Page<Door> page = doorJpaLoader.loadWithPageAndSort(PageRequest.of(0, 1), DoorSortBy.RANDOM);

        assertThat(page.getContent()).singleElement().satisfies(door -> assertThat(door.getUser())
                .isNotNull());
        assertThat(page.getTotalPages()).isEqualTo(1);
    }

    /** 조회 결과를 세션에서 떼어 낸다. 트랜잭션이 끝난 뒤 컨트롤러가 응답 DTO 를 만드는 시점과 같은 상태다. */
    private Door detached() {
        Door door = doorJpaLoader
                .loadWithPageAndSort(PageRequest.of(0, 10), DoorSortBy.LASTED)
                .getContent()
                .get(0);
        entityManager.clear();
        return door;
    }

    private void persistUserWithDecoratedDoor() {
        Users user = entityManager.persist(Users.builder()
                .name("문주인")
                .userCode("CODE-" + UUID.randomUUID().toString().substring(0, 8))
                .phoneNumber("01000000001")
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .build()
                .setRelationShip(Door.builder().build()));

        Handle handle = entityManager.persist(Handle.builder()
                .name("손잡이")
                .image(persistAsset("https://cdn.example.com/handle.png"))
                .position(Position.builder().dx(0.1).dy(0.508).build())
                .size(Map.of("width", 0.1))
                .build());
        entityManager.persist(HandleVariant.builder()
                .handle(handle)
                .image(persistAsset("https://cdn.example.com/handle_purple.png"))
                .slot("purple")
                .build());
        Paint paint = entityManager.persist(Paint.builder()
                .name("페인트")
                .image(persistAsset("https://cdn.example.com/paint.png"))
                .handleColorName("purple")
                .paintAspectRatio(0.6)
                .build());
        Sign sign = entityManager.persist(Sign.builder()
                .name("표찰")
                .image(persistAsset("https://cdn.example.com/sign.png"))
                .width(0.3)
                .position(Position.builder().dx(0.2).dy(0.3).build())
                .aspectRatio(1.2)
                .build());

        CurrentDoorDecoration decoration = entityManager.persist(CurrentDoorDecoration.builder()
                .door(user.getDoor())
                .handle(handle)
                .paint(paint)
                .currentHandleSettings(CurrentHandleSetting.builder()
                        .settings(Map.of("position", Map.of("dx", 0.78, "dy", 0.42), "size", Map.of("width", 0.12)))
                        .build())
                .currentPaintSettings(CurrentPaintSetting.builder()
                        .settings(Map.of("handleColorName", "purple", "aspectRatio", 0.6))
                        .build())
                .build());
        entityManager.persist(
                CurrentSign.of(sign, decoration, CurrentSignSetting.builder().build()));

        entityManager.flush();
        entityManager.clear();
    }

    private Asset persistAsset(final String fullUri) {
        return entityManager.persist(Asset.builder()
                .fullURI(fullUri)
                .contentType("image/png")
                .assetType(AssetType.SERVICE)
                .build());
    }
}
