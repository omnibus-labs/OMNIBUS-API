package umonaz.omnibus.api.timeline.request;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.common.CrudGroup.Patch;
import umonaz.omnibus.common.CrudGroup.Update;

/**
 * 이야기 저장 요청의 자산 아이디 검증.
 *
 * <p>{@code assets} 에 {@code @ValidUUID} 가 걸려 있었지만 그룹이 없어 {@code Default} 그룹에만 속했다. 컨트롤러는 {@code Create} ·
 * {@code Update} · {@code Patch} 로만 검증하므로 이 제약은 세 경로 어디에서도 실행되지 않았고, 형식이 아닌 아이디가 그대로
 * {@code TimeLineMapper} 의 {@code UUID.fromString} 까지 흘러가 400 이 아니라 500 이 됐다.
 *
 * <p>「걸어 두었으니 돌 것」이라고 믿기 쉬운 자리라 세 그룹 모두를 못 박아 둔다.
 */
@DisplayName("이야기 저장 요청 — 자산 아이디 검증")
class TimeLineRequestValidationTest {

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

    private Set<String> 검증한다(final TimeLineRequest request, final Class<?> group) {
        return validator.validate(request, group).stream()
                .map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
                .collect(Collectors.toSet());
    }

    private static TimeLineRequest 이야기(final Set<String> assetIds) {
        return TimeLineRequest.builder()
                .date(LocalDate.of(2026, 9, 5))
                .keyword("첫 만남")
                .content("그날의 이야기")
                .assets(assetIds)
                .build();
    }

    @Test
    @DisplayName("등록·수정·부분수정 세 경로에서 모두 형식이 틀린 아이디를 막는다")
    void 모든_경로에서_형식을_본다() {
        for (Class<?> group : new Class<?>[] {Create.class, Update.class, Patch.class}) {
            assertThat(검증한다(이야기(Set.of("not-a-uuid")), group))
                    .as("%s 그룹", group.getSimpleName())
                    .contains("assets 올바른 UUID 형식이 아닙니다.");
        }
    }

    @Test
    @DisplayName("이미지 없이 글만 남긴 이야기는 그대로 통과한다")
    void 자산이_없어도_통과한다() {
        assertThat(검증한다(이야기(null), Create.class)).isEmpty();
        assertThat(검증한다(이야기(Set.of()), Create.class)).isEmpty();
    }

    @Test
    @DisplayName("형식이 맞는 아이디는 통과한다")
    void 형식이_맞으면_통과한다() {
        assertThat(검증한다(이야기(Set.of(UUID.randomUUID().toString())), Create.class))
                .isEmpty();
    }
}
