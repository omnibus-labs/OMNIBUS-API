package umonaz.omnibus.usercode.usecase;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeAvailability;
import umonaz.omnibus.usercode.port.in.GetUserCodeAvailabilityService;
import umonaz.omnibus.usercode.port.out.UserCodeLoader;

/**
 * prefix 가용성 조회.
 *
 * <p>확정된 번호만 센다. hold 는 10분이면 사라지는 임시 상태라 여기에 반영하면 같은 prefix 의 잔여 수가 조회 시점마다 출렁인다.
 */
@UseCase
@RequiredArgsConstructor
public class GetUserCodeAvailabilityUseCase implements GetUserCodeAvailabilityService {

    private final UserCodeLoader userCodeLoader;

    @Override
    public UserCodeAvailability execute(final String rawPrefix) {
        final String prefix = UserCode.normalizePrefix(rawPrefix);
        final int remainingCount = UserCode.CAPACITY_PER_PREFIX
                - userCodeLoader.loadAssignedSuffixes(prefix).size();

        return UserCodeAvailability.builder()
                .prefix(prefix)
                .available(remainingCount > 0)
                .remainingCount(remainingCount)
                .build();
    }
}
