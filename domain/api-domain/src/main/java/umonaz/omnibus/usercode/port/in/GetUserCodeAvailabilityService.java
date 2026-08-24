package umonaz.omnibus.usercode.port.in;

import umonaz.omnibus.usercode.domain.model.UserCodeAvailability;

public interface GetUserCodeAvailabilityService {

    public UserCodeAvailability execute(final String prefix);
}
