package umonaz.omnibus.api.secrets.request;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.api.secrets.request.nested.PositionRequest;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.secrets.rdb.core.constant.SecretsType;

/**
 * 비밀 저장 요청의 검증 규칙.
 *
 * <p>이미지·음성 없이 텍스트만 남기는 것은 정상 사용이다. 그런데 {@code assetIds} 에 {@code @NotNull} · {@code @NotEmpty} 가 걸려 있어
 * {@code "assetIds": []} 가 「값이 빈 값입니다.」 로 400 이 됐다. 서비스는 처음부터 빈 목록을 지원했고 같은 모양인 이야기 저장도 통과하므로, 검증만
 * 어긋나 있었다.
 */
@DisplayName("비밀 저장 요청 — 검증 규칙")
class SecretsRequestValidationTest {

    private ValidatorFactory validatorFactory;
    private Validator validator;

    @BeforeEach
    void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterEach
    void tearDown() {
        validatorFactory.close();
    }

    private Set<String> 등록을_검증한다(final SecretsRequest request) {
        return validator.validate(request, Create.class).stream()
                .map(SecretsRequestValidationTest::describe)
                .collect(Collectors.toSet());
    }

    private Set<String> 수정을_검증한다(final SecretsRequest request) {
        return validator.validate(request, Patch.class).stream()
                .map(SecretsRequestValidationTest::describe)
                .collect(Collectors.toSet());
    }

    private static String describe(final ConstraintViolation<?> violation) {
        return violation.getPropertyPath() + " " + violation.getMessage();
    }

    private static SecretsRequest.SecretsRequestBuilder 텍스트_비밀() {
        return SecretsRequest.builder()
                .text("비밀 메모")
                .type(SecretsType.TEXT)
                .position(PositionRequest.builder().dx(0.14).dy(0.63).build());
    }

    @Test
    @DisplayName("빈 배열로 보낸 자산 목록을 막지 않는다 — 텍스트만 남기는 것은 정상 사용이다")
    void 빈_배열을_허용한다() {
        assertThat(등록을_검증한다(텍스트_비밀().assetIds(Set.of()).build())).isEmpty();
    }

    @Test
    @DisplayName("자산 목록을 아예 보내지 않아도 막지 않는다")
    void 필드가_없어도_허용한다() {
        assertThat(등록을_검증한다(텍스트_비밀().build())).isEmpty();
    }

    @Test
    @DisplayName("이미지를 붙인 요청은 그대로 통과한다")
    void 자산을_붙인_요청은_통과한다() {
        assertThat(등록을_검증한다(텍스트_비밀().type(SecretsType.IMAGE)
                        .assetIds(Set.of(UUID.randomUUID().toString()))
                        .build()))
                .isEmpty();
    }

    @Test
    @DisplayName("종류와 좌표는 여전히 필수다")
    void 종류와_좌표는_필수로_남는다() {
        final Set<String> violations = 등록을_검증한다(
                SecretsRequest.builder().text("비밀 메모").assetIds(Set.of()).build());

        assertThat(violations).containsExactlyInAnyOrder("type 값이 포함되어야 합니다.", "position 값이 포함되어야 합니다.");
    }

    @Test
    @DisplayName("UUID 형식이 아닌 자산 아이디를 잡아낸다 — 서비스까지 흘러가 500 이 되지 않는다")
    void 형식이_틀린_아이디를_막는다() {
        assertThat(등록을_검증한다(텍스트_비밀().assetIds(Set.of("not-a-uuid")).build()))
                .containsExactly("assetIds 올바른 UUID 형식이 아닙니다.");
    }

    /**
     * 컨트롤러가 {@code @Validated(Patch.class)} 로 검증하므로, 제약이 {@code Create} 그룹에만 있으면 수정 경로에서는 아무것도 검사하지 않는다.
     */
    @Test
    @DisplayName("같은 검증이 수정 경로에서도 돈다")
    void 수정에서도_형식을_본다() {
        assertThat(수정을_검증한다(
                        SecretsRequest.builder().assetIds(Set.of("not-a-uuid")).build()))
                .containsExactly("assetIds 올바른 UUID 형식이 아닙니다.");
    }

    @Test
    @DisplayName("수정은 아무 필드도 보내지 않아도 통과한다 — 부분 수정이다")
    void 수정은_빈_요청도_통과한다() {
        assertThat(수정을_검증한다(SecretsRequest.builder().build())).isEmpty();
    }

    @Test
    @DisplayName("컬럼 길이를 넘는 글을 잡아낸다 — 저장하는 순간 터져 500 이 되지 않는다")
    void 너무_긴_글을_막는다() {
        assertThat(등록을_검증한다(텍스트_비밀().text("가".repeat(256)).build())).containsExactly("text 비밀 내용은 255자 이하여야 합니다.");
        assertThat(등록을_검증한다(텍스트_비밀().text("가".repeat(255)).build())).isEmpty();
    }
}
