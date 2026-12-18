package umonaz.omnibus.usercode.dto;

import java.time.OffsetDateTime;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.users.domain.model.entity.Users;
import umonaz.omnibus.utils.KstTime;

@Getter
@RequiredArgsConstructor
@Builder
public final class UserCodeConfirmResponse {

    /** 확정된 고유번호 */
    private final String userCode;

    private final String assignedAt;

    public static UserCodeConfirmResponse of(final Users user) {
        return UserCodeConfirmResponse.builder()
                .userCode(user.getUserCode())
                .assignedAt(toOffsetDateTime(user))
                .build();
    }

    private static String toOffsetDateTime(final Users user) {
        return Objects.isNull(user.getUpdatedAt())
                ? OffsetDateTime.now(KstTime.ZONE).toString()
                : KstTime.iso(user.getUpdatedAt());
    }
}
