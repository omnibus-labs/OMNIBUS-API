package umonaz.omnibus.usercode.service;

import java.util.UUID;
import umonaz.omnibus.usercode.domain.command.UserCodeConfirmCommand;
import umonaz.omnibus.usercode.domain.command.UserCodePreviewCommand;
import umonaz.omnibus.usercode.domain.model.UserCodeAvailability;
import umonaz.omnibus.usercode.domain.model.UserCodePreview;
import umonaz.omnibus.users.domain.model.entity.Users;

public interface UserCodeService {

    public UserCodePreview previewUserCode(final UUID userId, final UserCodePreviewCommand command);

    public Users confirmUserCode(final UUID userId, final UserCodeConfirmCommand command);

    public UserCodeAvailability findAvailability(final String prefix);
}
