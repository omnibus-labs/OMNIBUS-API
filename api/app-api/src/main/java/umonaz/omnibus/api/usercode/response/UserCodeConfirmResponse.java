package umonaz.omnibus.api.usercode.response;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.model.entity.Users;

/** 확정 응답. */
@Getter
@RequiredArgsConstructor
@Builder
public final class UserCodeConfirmResponse {

    /** 확정된 고유번호 */
    private final String userCode;

    /** 확정 시각 (ISO 8601, offset 포함) */
    private final String assignedAt;

    /**
     * 확정 시각은 auditing 이 채운 {@code updatedAt} 을 쓴다. 응답을 만드는 시각이 아니라 실제로 DB 에 반영된 시각이다.
     */
    public static UserCodeConfirmResponse of(final Users user) {
        return UserCodeConfirmResponse.builder()
                .userCode(user.getUserCode())
                .assignedAt(toOffsetDateTime(user))
                .build();
    }

    private static String toOffsetDateTime(final Users user) {
        return Objects.isNull(user.getUpdatedAt())
                ? OffsetDateTime.now().toString()
                : user.getUpdatedAt()
                        .toLocalDateTime()
                        .atZone(ZoneId.systemDefault())
                        .toOffsetDateTime()
                        .toString();
    }
}
