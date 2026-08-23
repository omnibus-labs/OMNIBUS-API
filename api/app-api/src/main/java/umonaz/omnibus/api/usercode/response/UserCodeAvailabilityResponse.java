package umonaz.omnibus.api.usercode.response;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.usercode.domain.model.UserCodeAvailability;

/** prefix 가용성 응답. */
@Getter
@RequiredArgsConstructor
@Builder
public final class UserCodeAvailabilityResponse {

    /** 대문자로 정규화된 prefix */
    private final String prefix;

    /** 잔여 가용 개수가 1 이상인지 */
    private final boolean available;

    /** 해당 prefix 의 잔여 가용 개수 (최대 9999) */
    private final int remainingCount;

    public static UserCodeAvailabilityResponse of(final UserCodeAvailability availability) {
        return UserCodeAvailabilityResponse.builder()
                .prefix(availability.prefix())
                .available(availability.available())
                .remainingCount(availability.remainingCount())
                .build();
    }
}
