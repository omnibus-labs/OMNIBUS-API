package umonaz.omnibus.usercode.dto;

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
