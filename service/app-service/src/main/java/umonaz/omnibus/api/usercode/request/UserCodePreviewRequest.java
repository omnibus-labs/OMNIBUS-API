package umonaz.omnibus.api.usercode.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import umonaz.omnibus.common.CrudGroup.Create;
import umonaz.omnibus.usercode.domain.command.UserCodePreviewCommand;
import umonaz.omnibus.usercode.domain.model.UserCode;

/**
 * 고유번호 미리보기 요청 (생성하기 / 다시 생성하기).
 *
 * <p>suffix 는 API 경계에서 항상 4자리 zero-padding 문자열이다. 앱이 화면에 보이는 표기를 그대로 보내면 되고, 정수 변환은 서버가 한다.
 */
public record UserCodePreviewRequest(
        @Schema(description = "고유번호 이름. 영문 2~10자이며 서버에서 대문자로 정규화한다.", example = "APPLE")
                @NotBlank(message = "고유번호 이름을 입력해 주세요.", groups = Create.class)
                @Pattern(regexp = "^[A-Za-z]{2,10}$", message = "고유번호 이름은 영문 2~10자로 입력해 주세요.", groups = Create.class)
                String prefix,
        @Schema(description = "이번 배정에서 제외할 suffix. 다시 생성하기 시 현재 화면의 4자리 suffix 를 담는다.", example = "[\"0427\"]")
                List<@Pattern(regexp = "^[0-9]{4}$", message = "suffix 는 4자리 숫자여야 합니다.", groups = Create.class) String>
                        excludeSuffixes,
        @Schema(
                        description = "이전 미리보기에서 받은 hold ID. 있으면 기존 예약을 해제하고 새 예약을 발급한다.",
                        example = "550e8400-e29b-41d4-a716-446655440000")
                String holdId) {

    public UserCodePreviewCommand toCommand() {
        return UserCodePreviewCommand.builder()
                .prefix(prefix)
                .excludeSuffixes(toSuffixes())
                .previousHoldId(toPreviousHoldId())
                .build();
    }

    private Set<Integer> toSuffixes() {
        return Objects.isNull(excludeSuffixes)
                ? Set.of()
                : excludeSuffixes.stream()
                        .filter(Objects::nonNull)
                        .map(UserCode::parseSuffix)
                        .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * 형식이 어긋난 holdId 는 "예약 없음" 으로 본다.
     *
     * <p>이전 예약 해제는 부수적인 정리 작업이라, 여기서 400 을 내면 정작 목적인 새 번호 발급이 막힌다.
     */
    private UUID toPreviousHoldId() {
        if (Objects.isNull(holdId) || holdId.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(holdId);
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }
}
