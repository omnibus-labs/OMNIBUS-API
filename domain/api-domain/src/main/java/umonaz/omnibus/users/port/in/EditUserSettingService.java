package umonaz.omnibus.users.port.in;

import java.util.UUID;
import umonaz.omnibus.users.domain.command.UserSettingsPatchCommand;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface EditUserSettingService {

    Users patch(final UUID userId, final UserSettingsPatchCommand command);
}
