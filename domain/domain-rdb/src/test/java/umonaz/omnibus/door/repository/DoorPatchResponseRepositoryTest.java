package umonaz.omnibus.door.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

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
import umonaz.omnibus.door.domain.model.vo.CurrentHandleSetting;
import umonaz.omnibus.door.domain.model.vo.CurrentPaintSetting;
import umonaz.omnibus.door.domain.model.vo.CurrentSignSetting;
import umonaz.omnibus.postit.domain.model.constant.Color;
import umonaz.omnibus.postit.domain.model.entity.PostIt;
import umonaz.omnibus.users.domain.model.constant.Gender;
import umonaz.omnibus.users.domain.model.constant.VerificationAgency;
import umonaz.omnibus.users.domain.model.entity.Users;

@DataJpaTest(properties = "spring.flyway.enabled=false")
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("DoorRepository — 꾸미기 저장 직후의 문 조회(PATCH /api/mydoor 응답)")
class DoorPatchResponseRepositoryTest {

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

    private UUID doorId;

    @BeforeEach
    void setUp() {
        doorId = persistUserWithDecoratedDoor();
    }

    private Door 저장_뒤_다시_읽는다() {
        entityManager.flush();
        entityManager.clear();

        Door reloaded = doorRepository.findWithDetailsById(doorId).orElseThrow();
        entityManager.clear();
        return reloaded;
    }

    @Test
    @DisplayName("세션이 닫힌 뒤에도 응답에 실리는 연관을 모두 읽을 수 있다")
    void findWithDetailsById_응답_연관을_모두_초기화한다() {
        Door door = 저장_뒤_다시_읽는다();

        CurrentDoorDecoration decoration = door.getCurrentDoorDecoration();
        assertThatCode(() -> {
                    assertThat(door.getUser().getImage().getFullURI()).isEqualTo("https://cdn.example.com/profile.png");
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
                    assertThat(door.getPostits())
                            .singleElement()
                            .extracting(postIt -> postIt.getColor().getValue())
                            .isEqualTo("yellow");
                })
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("저장한 손잡이 layout 이 응답에 그대로 실린다")
    void findWithDetailsById_저장한_layout_을_싣는다() {
        assertThat(저장_뒤_다시_읽는다()
                        .getCurrentDoorDecoration()
                        .getCurrentHandleSettings()
                        .getSettings())
                .containsEntry("size", Map.of("width", 0.2128));
    }

    private UUID persistUserWithDecoratedDoor() {
        Users user = entityManager.persist(Users.builder()
                .name("문주인")
                .userCode("CODE-" + UUID.randomUUID().toString().substring(0, 8))
                .phoneNumber("01000000001")
                .gender(Gender.MALE)
                .verificationAgency(VerificationAgency.NICE)
                .ciHash("ci-" + UUID.randomUUID())
                .diHash("di-" + UUID.randomUUID())
                .image(persistAsset("https://cdn.example.com/profile.png"))
                .build()
                .setRelationShip(Door.builder().build()));

        Handle handle = entityManager.persist(Handle.builder()
                .name("클래식 손잡이")
                .image(persistAsset("https://cdn.example.com/handle.png"))
                .position(Position.builder().dx(0.1).dy(0.508).build())
                .size(Map.of("width", 0.2187))
                .build());
        entityManager.persist(HandleVariant.builder()
                .handle(handle)
                .image(persistAsset("https://cdn.example.com/handle_purple.png"))
                .slot("purple")
                .build());
        Paint paint = entityManager.persist(Paint.builder()
                .name("퍼플 도어")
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
                        .settings(Map.of("position", Map.of("dx", 0.1, "dy", 0.428), "size", Map.of("width", 0.2128)))
                        .build())
                .currentPaintSettings(CurrentPaintSetting.builder()
                        .settings(Map.of("handleColorName", "purple", "aspectRatio", 0.6))
                        .build())
                .build());
        entityManager.persist(
                CurrentSign.of(sign, decoration, CurrentSignSetting.builder().build()));

        entityManager.persist(PostIt.builder()
                .ownerDoor(user.getDoor())
                .authorUser(user)
                .message("문 잘 봤어요")
                .color(Color.YELLOW)
                .position(umonaz.omnibus.postit.domain.model.vo.Position.builder()
                        .dx(0.4)
                        .dy(0.6)
                        .build())
                .build());

        entityManager.flush();
        entityManager.clear();
        return user.getDoor().getId();
    }

    private Asset persistAsset(final String fullUri) {
        return entityManager.persist(Asset.builder()
                .fullURI(fullUri)
                .contentType("image/png")
                .assetType(AssetType.SERVICE)
                .build());
    }
}
