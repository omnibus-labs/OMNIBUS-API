package umonaz.omnibus.usercode.usecase;

import lombok.RequiredArgsConstructor;
import umonaz.omnibus.service.annotation.UseCase;
import umonaz.omnibus.usercode.domain.model.UserCode;
import umonaz.omnibus.usercode.domain.model.UserCodeAvailability;
import umonaz.omnibus.usercode.port.in.GetUserCodeAvailabilityService;
import umonaz.omnibus.usercode.port.out.UserCodeLoader;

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
