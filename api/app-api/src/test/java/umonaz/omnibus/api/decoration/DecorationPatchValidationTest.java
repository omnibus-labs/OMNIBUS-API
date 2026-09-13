package umonaz.omnibus.api.decoration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorFactory;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.api.door.request.door.DoorRequest;
import umonaz.omnibus.api.door.request.door.nested.CurrentPaintRequest;
import umonaz.omnibus.api.door.request.door.nested.CurrentSignRequest;
import umonaz.omnibus.api.room.request.RoomRequest;
import umonaz.omnibus.api.room.request.nested.CurrentPropRequest;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.decoration.port.in.FindDoorDecorationService;
import umonaz.omnibus.global.validator.ExistDoorDecorationValidator;
import umonaz.omnibus.global.validator.ExistInteriorValidator;
import umonaz.omnibus.interior.usecase.CheckInteriorUseCase;

/**
 * 꾸미기 저장 요청의 아이디 검증이 실제로 돌아가는지 확인한다.
 *
 * <p>중첩 필드에 {@code @Valid} 가 없으면 Bean Validation 은 그 아래로 내려가지 않는다. 그래서 {@code signId} · {@code propId} 에 걸어 둔 제약이 한
 * 번도 실행되지 않았고, UUID 형식이 아닌 아이디가 그대로 통과해 {@code UUID.fromString} 에서 터졌다. 사용자에게는 400 이 아니라 500 으로 보였다.
 *
 * <p>제약이 {@code Patch} 그룹에 들어 있는지도 함께 본다. 두 컨트롤러 모두 {@code @Validated(Patch.class)} 로 검증하는데 제약이 {@code Create} ·
 * {@code Update} 에만 걸려 있으면 저장 경로에서는 아무것도 검사하지 않는다.
 */
@DisplayName("꾸미기 저장 요청 — 아이디 검증")
class DecorationPatchValidationTest {

    /** 카탈로그에 실제로 있는 아이디. 이것만 통과해야 한다. */
    private static final UUID KNOWN_ID = UUID.randomUUID();

    private ValidatorFactory validatorFactory;
    private Validator validator;

    @BeforeEach
    void setUp() {
        validatorFactory = Validation.byDefaultProvider()
                .configure()
                .constraintValidatorFactory(new CatalogStubValidatorFactory())
                .buildValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterEach
    void tearDown() {
        validatorFactory.close();
    }

    @Nested
    @DisplayName("문 표지판")
    class DoorSigns {

        private Set<String> 검증한다(final DoorRequest request) {
            return messagesOf(validator.validate(request, Patch.class));
        }

        @Test
        @DisplayName("UUID 형식이 아닌 표지판 아이디를 잡아낸다 — 서비스까지 흘러가 500 이 되지 않는다")
        void 형식이_틀린_아이디를_막는다() {
            Set<String> violations = 검증한다(DoorRequest.builder()
                    .currentSignRequest(Set.of(
                            CurrentSignRequest.builder().signId("not-a-uuid").build()))
                    .build());

            assertThat(violations).contains("올바른 UUID 형식이 아닙니다.");
        }

        @Test
        @DisplayName("아이디 없는 표지판을 잡아낸다 — 「없음」은 빈 배열로 말한다")
        void 아이디가_비면_막는다() {
            Set<String> violations = 검증한다(DoorRequest.builder()
                    .currentSignRequest(Set.of(CurrentSignRequest.builder().build()))
                    .build());

            assertThat(violations).contains("표지판 ID는 필수입니다");
        }

        @Test
        @DisplayName("카탈로그에 없는 표지판을 잡아낸다 — 조용히 빠뜨리고 200 을 내려주지 않는다")
        void 없는_표지판을_막는다() {
            Set<String> violations = 검증한다(DoorRequest.builder()
                    .currentSignRequest(Set.of(CurrentSignRequest.builder()
                            .signId(UUID.randomUUID().toString())
                            .build()))
                    .build());

            assertThat(violations).contains("해당 ID가 존재하지 않습니다");
        }

        @Test
        @DisplayName("페인트 아이디도 같은 규칙으로 본다")
        void 페인트_아이디도_본다() {
            Set<String> violations = 검증한다(DoorRequest.builder()
                    .currentPaintRequest(
                            CurrentPaintRequest.builder().paintId("not-a-uuid").build())
                    .build());

            assertThat(violations).contains("올바른 UUID 형식이 아닙니다.");
        }

        @Test
        @DisplayName("표지판을 전부 뗀 요청은 그대로 통과한다")
        void 빈_배열은_통과한다() {
            assertThat(검증한다(DoorRequest.builder().currentSignRequest(Set.of()).build()))
                    .isEmpty();
        }

        @Test
        @DisplayName("문 조회 응답의 표지판 이름을 signId 로 보낸 요청은 막는다 — catalogId 에 이름이 내려가던 시절의 앱 요청")
        void 표지판_이름은_아이디가_아니다() {
            Set<String> violations = 검증한다(DoorRequest.builder()
                    .currentSignRequest(
                            Set.of(CurrentSignRequest.builder().signId("표지판 B").build()))
                    .build());

            assertThat(violations).contains("올바른 UUID 형식이 아닙니다.");
        }

        @Test
        @DisplayName("카탈로그에 있는 표지판은 그대로 통과한다")
        void 아는_표지판은_통과한다() {
            assertThat(검증한다(DoorRequest.builder()
                            .currentSignRequest(Set.of(CurrentSignRequest.builder()
                                    .signId(KNOWN_ID.toString())
                                    .build()))
                            .build()))
                    .isEmpty();
        }
    }

    @Nested
    @DisplayName("방 소품")
    class RoomProps {

        private Set<String> 검증한다(final RoomRequest request) {
            return messagesOf(validator.validate(request, Patch.class));
        }

        @Test
        @DisplayName("UUID 형식이 아닌 소품 아이디를 잡아낸다")
        void 형식이_틀린_아이디를_막는다() {
            Set<String> violations = 검증한다(RoomRequest.builder()
                    .currentPropRequests(Set.of(
                            CurrentPropRequest.builder().propId("not-a-uuid").build()))
                    .build());

            assertThat(violations).contains("올바른 UUID 형식이 아닙니다.");
        }

        @Test
        @DisplayName("카탈로그에 없는 소품을 잡아낸다")
        void 없는_소품을_막는다() {
            Set<String> violations = 검증한다(RoomRequest.builder()
                    .currentPropRequests(Set.of(CurrentPropRequest.builder()
                            .propId(UUID.randomUUID().toString())
                            .build()))
                    .build());

            assertThat(violations).contains("해당 ID가 존재하지 않습니다");
        }

        @Test
        @DisplayName("소품을 전부 치운 요청은 그대로 통과한다")
        void 빈_배열은_통과한다() {
            assertThat(검증한다(RoomRequest.builder().currentPropRequests(Set.of()).build()))
                    .isEmpty();
        }

        @Test
        @DisplayName("앱이 실제로 보내는 소품 설정은 그대로 통과한다")
        void 실제_설정은_통과한다() {
            assertThat(검증한다(RoomRequest.builder()
                            .currentPropRequests(Set.of(소품(Map.of(
                                    "name",
                                    "Desk & Chair",
                                    "selectedColorName",
                                    "BROWN",
                                    "colorIndex",
                                    0,
                                    "isFlipped",
                                    false,
                                    "position",
                                    Map.of("dx", 0.5, "dy", 0.5)))))
                            .build()))
                    .isEmpty();
        }
    }

    /**
     * 설정 맵은 서버가 뜻을 읽지 않고 JSON 컬럼에 넣었다가 조회에서 그대로 돌려주는 값이다. 형식을 강제할 수는 없어도 크기는 막아야 한다. 막지 않으면
     * 가입한 사용자 누구나 자기 방 하나로 저장소와 응답 크기를 원하는 만큼 부풀릴 수 있고, 그 방은 방문자에게도 그대로 내려간다.
     */
    @Nested
    @DisplayName("방 소품 — 설정 크기")
    class RoomPropSettings {

        private static final String TOO_BIG = "소품 설정 값이 허용된 크기를 넘었습니다";

        private Set<String> 검증한다(final Map<String, Object> settings) {
            return messagesOf(validator.validate(
                    RoomRequest.builder()
                            .currentPropRequests(Set.of(소품(settings)))
                            .build(),
                    Patch.class));
        }

        @Test
        @DisplayName("키를 잔뜩 실은 설정을 막는다")
        void 키가_너무_많으면_막는다() {
            Map<String, Object> settings = new HashMap<>();
            for (int index = 0; index < 200; index++) {
                settings.put("key" + index, index);
            }

            assertThat(검증한다(settings)).contains(TOO_BIG);
        }

        @Test
        @DisplayName("긴 문자열 하나만으로도 막는다 — 키 개수만 세면 빠져나간다")
        void 문자열이_너무_길면_막는다() {
            assertThat(검증한다(Map.of("name", "가".repeat(10_000)))).contains(TOO_BIG);
        }

        @Test
        @DisplayName("깊게 감싼 설정을 막는다 — 넓지 않아도 깊으면 응답을 부풀린다")
        void 너무_깊으면_막는다() {
            Map<String, Object> nested = Map.of("leaf", 1);
            for (int depth = 0; depth < 20; depth++) {
                nested = Map.of("wrap", nested);
            }

            assertThat(검증한다(nested)).contains(TOO_BIG);
        }

        @Test
        @DisplayName("배열에 숨긴 값도 함께 센다 — 맵만 세면 배열로 빠져나간다")
        void 배열도_센다() {
            assertThat(검증한다(Map.of(
                            "history",
                            java.util.stream.IntStream.range(0, 500).boxed().toList())))
                    .contains(TOO_BIG);
        }

        @Test
        @DisplayName("설정을 보내지 않은 소품은 그대로 통과한다")
        void 설정이_없으면_통과한다() {
            assertThat(messagesOf(validator.validate(
                            RoomRequest.builder()
                                    .currentPropRequests(Set.of(소품(null)))
                                    .build(),
                            Patch.class)))
                    .isEmpty();
        }

        @Test
        @DisplayName("소품 목록 자체가 길면 막는다 — 아이디마다 카탈로그를 한 번씩 조회한다")
        void 소품이_너무_많으면_막는다() {
            Set<CurrentPropRequest> tooMany = java.util.stream.IntStream.range(0, 200)
                    .mapToObj(index -> CurrentPropRequest.builder()
                            .propId(KNOWN_ID.toString())
                            .settings(Map.of("order", index))
                            .build())
                    .collect(Collectors.toSet());

            assertThat(messagesOf(validator.validate(
                            RoomRequest.builder().currentPropRequests(tooMany).build(), Patch.class)))
                    .contains("한 번에 놓을 수 있는 소품은 50개까지입니다");
        }
    }

    private static CurrentPropRequest 소품(final Map<String, Object> settings) {
        return CurrentPropRequest.builder()
                .propId(KNOWN_ID.toString())
                .settings(settings)
                .build();
    }

    private static Set<String> messagesOf(final Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.toSet());
    }

    /**
     * 카탈로그 조회를 대신하는 검증기 공장.
     *
     * <p>{@code ExistDoorDecorationValidator} · {@code ExistInteriorValidator} 는 스프링 빈을 생성자로 받아 기본 공장이 만들지 못한다.
     * {@link #KNOWN_ID} 하나만 아는 카탈로그를 끼워 넣는다.
     */
    private static final class CatalogStubValidatorFactory implements ConstraintValidatorFactory {

        @Override
        @SuppressWarnings("unchecked")
        public <T extends ConstraintValidator<?, ?>> T getInstance(final Class<T> key) {
            if (key == ExistDoorDecorationValidator.class) {
                return (T) new ExistDoorDecorationValidator(stubDecorationCatalog());
            }
            if (key == ExistInteriorValidator.class) {
                return (T) new ExistInteriorValidator(stubInteriorCatalog());
            }
            try {
                return key.getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException(exception);
            }
        }

        @Override
        public void releaseInstance(final ConstraintValidator<?, ?> instance) {}

        private static FindDoorDecorationService stubDecorationCatalog() {
            FindDoorDecorationService catalog = mock(FindDoorDecorationService.class);
            given(catalog.execute(any(UUID.class)))
                    .willAnswer(invocation -> KNOWN_ID.equals(invocation.getArgument(0)));
            given(catalog.execute(anyCollection())).willAnswer(invocation -> {
                Collection<UUID> ids = invocation.getArgument(0);
                return ids.stream().allMatch(KNOWN_ID::equals);
            });
            return catalog;
        }

        private static CheckInteriorUseCase stubInteriorCatalog() {
            CheckInteriorUseCase catalog = mock(CheckInteriorUseCase.class);
            given(catalog.execute(any(UUID.class)))
                    .willAnswer(invocation -> KNOWN_ID.equals(invocation.getArgument(0)));
            given(catalog.execute(anyCollection())).willAnswer(invocation -> {
                Collection<UUID> ids = invocation.getArgument(0);
                return ids.stream().allMatch(KNOWN_ID::equals);
            });
            return catalog;
        }
    }
}
